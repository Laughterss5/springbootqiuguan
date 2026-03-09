package com.ytt.sports.controller;

import com.ytt.sports.entity.Payment;
import com.ytt.sports.entity.Reservation;
import com.ytt.sports.entity.User;
import com.ytt.sports.service.PaymentService;
import com.ytt.sports.service.ReservationService;
import com.ytt.sports.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final PaymentService paymentService;
    private final UserService userService;

    public ReservationController(ReservationService reservationService, PaymentService paymentService,
            UserService userService) {
        this.reservationService = reservationService;
        this.paymentService = paymentService;
        this.userService = userService;
    }

    @PostMapping
    public Reservation create(@RequestBody Reservation body, Authentication auth) {
        String username = auth.getName();
        User u = userService.findByUsername(username);
        body.setUserId(u.getId());
        return reservationService.createReservation(body);
    }

    @GetMapping("/me")
    public List<java.util.Map<String, Object>> myReservations(Authentication auth) {
        String username = auth.getName();
        User u = userService.findByUsername(username);
        List<Reservation> list = reservationService.listByUser(u.getId());
        List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (Reservation r : list) {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", r.getId());
            map.put("timeslotId", r.getTimeslotId());
            map.put("amount", r.getAmount());
            map.put("status", r.getStatus());
            map.put("createdAt", r.getCreatedAt());
            map.put("qrCode", r.getQrCode());
            map.put("checkedInAt", r.getCheckedInAt());

            // Enrich with Timeslot, Court, Venue details
            com.ytt.sports.entity.Timeslot slot = com.ytt.sports.common.util.SpringContextUtil
                    .getBean(com.ytt.sports.service.TimeslotService.class).getById(r.getTimeslotId());
            if (slot != null) {
                map.put("date", slot.getDate());
                map.put("startTime", slot.getStartTime());
                map.put("endTime", slot.getEndTime());
                com.ytt.sports.entity.Court court = com.ytt.sports.common.util.SpringContextUtil
                        .getBean(com.ytt.sports.service.CourtService.class).getById(slot.getCourtId());
                if (court != null) {
                    map.put("courtName", court.getName());
                    com.ytt.sports.entity.Venue venue = com.ytt.sports.common.util.SpringContextUtil
                            .getBean(com.ytt.sports.service.VenueService.class).getById(court.getVenueId());
                    if (venue != null) {
                        map.put("venueName", venue.getName());
                        map.put("address", venue.getAddress());
                    }
                }
            }
            result.add(map);
        }
        return result;
    }

    @PostMapping("/{id}/pay")
    public Payment pay(@PathVariable Long id) {
        return paymentService.pay(id);
    }

    @PostMapping("/{id}/cancel")
    public Reservation cancel(@PathVariable Long id, Authentication auth) {
        User u = userService.findByUsername(auth.getName());
        return reservationService.cancel(u.getId(), id);
    }

    @PostMapping("/{id}/reschedule")
    public Reservation reschedule(@PathVariable Long id, @RequestParam Long newTimeslotId, Authentication auth) {
        User u = userService.findByUsername(auth.getName());
        return reservationService.reschedule(u.getId(), id, newTimeslotId);
    }

    @PostMapping("/{id}/checkin")
    public Reservation checkin(@PathVariable Long id) {
        return reservationService.checkin(id);
    }

    @PostMapping("/{id}/complete")
    public Reservation complete(@PathVariable Long id) {
        return reservationService.complete(id);
    }
}
