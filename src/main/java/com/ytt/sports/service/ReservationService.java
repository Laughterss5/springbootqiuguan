package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Reservation;

import java.util.List;

public interface ReservationService extends IService<Reservation> {
    Reservation createReservation(Reservation reservation);
    void expirePendingReservations();

    List<Reservation> listByUser(Long userId);

    Reservation cancel(Long userId, Long id);
    Reservation reschedule(Long userId, Long id, Long newTimeslotId);
    Reservation checkin(Long id);
    Reservation complete(Long id);
}
