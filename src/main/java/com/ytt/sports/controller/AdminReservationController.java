package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Reservation;
import com.ytt.sports.service.ReservationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reservations")
public class AdminReservationController {
  private final ReservationService reservationService;
  private final com.ytt.sports.service.TimeslotService timeslotService;

  public AdminReservationController(ReservationService reservationService,
      com.ytt.sports.service.TimeslotService timeslotService) {
    this.reservationService = reservationService;
    this.timeslotService = timeslotService;
  }

  @GetMapping("/matrix")
  public java.util.List<java.util.Map<String, Object>> matrix(@RequestParam String date) {
    // 1. Get timeslots for this date
    java.util.List<com.ytt.sports.entity.Timeslot> slots = timeslotService.list(
        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.ytt.sports.entity.Timeslot>()
            .eq(com.ytt.sports.entity.Timeslot::getDate, date));
    if (slots.isEmpty())
      return java.util.Collections.emptyList();

    // 2. Get reservations
    java.util.List<Long> slotIds = slots.stream().map(com.ytt.sports.entity.Timeslot::getId)
        .collect(java.util.stream.Collectors.toList());
    java.util.List<Reservation> resList = reservationService.list(
        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Reservation>()
            .in(Reservation::getTimeslotId, slotIds));

    // 3. Combine
    java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
    for (Reservation r : resList) {
      com.ytt.sports.entity.Timeslot t = slots.stream().filter(s -> s.getId().equals(r.getTimeslotId())).findFirst()
          .orElse(null);
      if (t != null) {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("id", r.getId());
        map.put("userId", r.getUserId());
        map.put("status", r.getStatus());
        map.put("courtId", t.getCourtId());
        map.put("startTime", t.getStartTime());
        map.put("endTime", t.getEndTime());
        result.add(map);
      }
    }
    return result;
  }

  @GetMapping
  public IPage<Reservation> list(@RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) Long userId) {
    Page<Reservation> p = new Page<>(page, size);
    LambdaQueryWrapper<Reservation> w = new LambdaQueryWrapper<>();
    if (status != null && !status.isEmpty())
      w.eq(Reservation::getStatus, status);
    if (userId != null)
      w.eq(Reservation::getUserId, userId);
    w.orderByDesc(Reservation::getId);
    return reservationService.page(p, w);
  }

  @PostMapping("/{id}/approve")
  public Reservation approve(@PathVariable Long id) {
    Reservation r = reservationService.getById(id);
    if (r == null)
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,
          "预约不存在");
    if (!"PENDING_PAYMENT".equals(r.getStatus()))
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
          "当前状态不可审批");
    r.setStatus("APPROVED");
    reservationService.updateById(r);
    return r;
  }

  @PostMapping("/{id}/reject")
  public Reservation reject(@PathVariable Long id) {
    Reservation r = reservationService.getById(id);
    if (r == null)
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,
          "预约不存在");
    if (!"PENDING_PAYMENT".equals(r.getStatus()))
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
          "当前状态不可拒绝");
    r.setStatus("REJECTED");
    reservationService.updateById(r);
    return r;
  }
}
