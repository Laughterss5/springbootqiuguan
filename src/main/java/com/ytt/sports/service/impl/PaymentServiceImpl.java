package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Payment;
import com.ytt.sports.entity.Reservation;
import com.ytt.sports.entity.Wallet;
import com.ytt.sports.mapper.PaymentMapper;
import com.ytt.sports.service.PaymentService;
import com.ytt.sports.service.WalletService;
import com.ytt.sports.mapper.ReservationMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {
  private final ReservationMapper reservationMapper;
  private final WalletService walletService;

  public PaymentServiceImpl(ReservationMapper reservationMapper, WalletService walletService) {
    this.reservationMapper = reservationMapper;
    this.walletService = walletService;
  }

  @Override
  public Payment pay(Long reservationId) {
    Reservation r = reservationMapper.selectById(reservationId);
    BigDecimal price = r.getAmount();
    Wallet myWallet = walletService.getMyWallet(r.getUserId());
    if (myWallet.getBalance().doubleValue() < price.doubleValue()) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "当前余额不足,请充值！");
    }
    Payment p = new Payment();
    p.setReservationId(reservationId);
    p.setMethod("WALLET");
    p.setAmount(r.getAmount());
    p.setStatus("SUCCESS");
    p.setTransactionNo(UUID.randomUUID().toString());
    p.setPaidAt(LocalDateTime.now());
    walletService.deduct(r.getUserId(), p.getAmount());
    save(p);
    r.setStatus("PAID");
    reservationMapper.updateById(r);
    return p;
  }

  @Override
  public Payment createPending(Long reservationId) {
    Reservation r = reservationMapper.selectById(reservationId);
    if (r == null)
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,
          "预约不存在");
    Payment p = new Payment();
    p.setReservationId(reservationId);
    p.setMethod("WALLET");
    p.setAmount(r.getAmount());
    p.setStatus("PENDING");
    save(p);
    return p;
  }

  @Override
  @org.springframework.transaction.annotation.Transactional
  public void refund(Long reservationId) {
    Reservation r = reservationMapper.selectById(reservationId);
    if (r == null)
      return;

    // Refund to wallet
    walletService.recharge(r.getUserId(), r.getAmount());

    // Update payment status
    com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Payment> query = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
    query.eq(Payment::getReservationId, reservationId).eq(Payment::getStatus, "SUCCESS");
    Payment p = getOne(query);
    if (p != null) {
      p.setStatus("REFUNDED");
      updateById(p);
    }
  }
}
