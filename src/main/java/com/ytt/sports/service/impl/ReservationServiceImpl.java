package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Reservation;
import com.ytt.sports.entity.Timeslot;
import com.ytt.sports.mapper.ReservationMapper;
import com.ytt.sports.service.ReservationService;
import com.ytt.sports.service.TimeslotService;
import com.ytt.sports.service.BlacklistService;
import com.ytt.sports.service.RuleService;
import com.ytt.sports.service.NotificationService;
import com.ytt.sports.service.PaymentService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@lombok.extern.slf4j.Slf4j
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {
    private final TimeslotService timeslotService;
    private final BlacklistService blacklistService;
    private final RuleService ruleService;
    private final NotificationService notificationService;
    private final PaymentService paymentService;

    public ReservationServiceImpl(TimeslotService timeslotService, BlacklistService blacklistService,
            RuleService ruleService, NotificationService notificationService, PaymentService paymentService) {
        this.timeslotService = timeslotService;
        this.blacklistService = blacklistService;
        this.ruleService = ruleService;
        this.notificationService = notificationService;
        this.paymentService = paymentService;
    }

//    预约
    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public Reservation createReservation(Reservation reservation) {
        Long userId = reservation.getUserId();
        Long timeslotId = reservation.getTimeslotId();

//        检查
        if (blacklistService.isBlocked(userId)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, "您暂时无法预约");
        }

        // 1. Lock the slot first (prevent overbooking) //
        // 2. 关键步骤：锁定场地时段 (防止重复预约)
        boolean locked = timeslotService.lockSlot(timeslotId);
        if (!locked) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "时段已被预约");
        }

        // 3. 构建预约订单对象
        Timeslot slot = timeslotService.getById(timeslotId);
        Reservation r = new Reservation();
        r.setUserId(userId);
        r.setTimeslotId(timeslotId);
        r.setCustomerName(reservation.getCustomerName());
        r.setCustomerPhone(reservation.getCustomerPhone());
        r.setNote(reservation.getNote());
        // ... (设置价格、状态、订单号等)

        r.setAmount(slot.getPrice() != null ? slot.getPrice() : new BigDecimal("0"));
        r.setStatus("PENDING_PAYMENT");
        r.setOrderNo(java.util.UUID.randomUUID().toString());
        r.setExpireAt(LocalDateTime.now().plusMinutes(ruleService.current().getPaymentTimeoutMinutes()));
        // 4. 保存到数据库
        try {
            save(r);
        } catch (Exception e) {
            log.error("Failed to create reservation", e);
            // Unlock if save fails (though transaction rollback should handle it, explicit
            // is safer if no transaction)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "创建预约失败");
        }

        // 5. 创建待支付单并发送通知
        paymentService.createPending(r.getId());
        notificationService.send(userId, "RESERVATION_CREATED", "预约已创建，待支付");
        return r;
    }

    @Override
    public void expirePendingReservations() {
        List<Reservation> list = list(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, "PENDING_PAYMENT").lt(Reservation::getExpireAt, LocalDateTime.now()));
        for (Reservation r : list) {
            r.setStatus("EXPIRED");
            updateById(r);
            // Unlock the slot
            timeslotService.unlockSlot(r.getTimeslotId());
        }
    }

    @Scheduled(fixedDelay = 60000)
    public void scheduledExpiry() {
        expirePendingReservations();
    }

    @Override
    public List<Reservation> listByUser(Long userId) {
        return list(new LambdaQueryWrapper<Reservation>().eq(Reservation::getUserId, userId));
    }

    public Reservation cancel(Long userId, Long id) {
        Reservation r = getById(id);
        if (r == null || !r.getUserId().equals(userId))
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "预约不存在");
        if ("PAID".equals(r.getStatus()) || "SCHEDULED".equals(r.getStatus())) {
            int min = ruleService.current().getCancelMinHours();
            Timeslot slot = timeslotService.getById(r.getTimeslotId());
            java.time.LocalDateTime start = java.time.LocalDateTime.of(slot.getDate(), slot.getStartTime());
            if (java.time.Duration.between(java.time.LocalDateTime.now(), start).toHours() < min)
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "已过可免费取消时间");

            // Refund
            paymentService.refund(id);
        }
        r.setStatus("CANCELLED");
        updateById(r);
        // Unlock slot
        timeslotService.unlockSlot(r.getTimeslotId());
        notificationService.send(userId, "RESERVATION_CANCELLED", "预约已取消");
        return r;
    }

    public Reservation reschedule(Long userId, Long id, Long newTimeslotId) {
        Reservation r = getById(id);
        if (r == null || !r.getUserId().equals(userId))
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "预约不存在");
        if (!"PAID".equals(r.getStatus()) && !"SCHEDULED".equals(r.getStatus()))
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "当前状态不可改签");
        r.setTimeslotId(newTimeslotId);
        try {
            updateById(r);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "新时段已被预约");
        }
        notificationService.send(userId, "RESERVATION_RESCHEDULED", "预约已改签");
        return r;
    }

    public Reservation checkin(Long id) {
        Reservation r = getById(id);
        if (r == null)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "预约不存在");
        r.setQrCode(r.getQrCode() != null ? r.getQrCode() : java.util.UUID.randomUUID().toString());
        r.setStatus("ONGOING");
        r.setCheckedInAt(LocalDateTime.now());
        updateById(r);
        return r;
    }

    public Reservation complete(Long id) {
        Reservation r = getById(id);
        if (r == null)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "预约不存在");
        r.setStatus("COMPLETED");
        updateById(r);
        return r;
    }
}
