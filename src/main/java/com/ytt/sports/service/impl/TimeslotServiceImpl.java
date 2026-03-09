package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Timeslot;
import com.ytt.sports.entity.Court;
import com.ytt.sports.entity.Venue;
import com.ytt.sports.mapper.TimeslotMapper;
import com.ytt.sports.service.TimeslotService;
import com.ytt.sports.service.CourtService;
import com.ytt.sports.service.VenueService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.util.List;

@Service
public class TimeslotServiceImpl extends ServiceImpl<TimeslotMapper, Timeslot> implements TimeslotService {
    private final CourtService courtService;
    private final VenueService venueService;

    public TimeslotServiceImpl(CourtService courtService, VenueService venueService) {
        this.courtService = courtService;
        this.venueService = venueService;
    }

    @Override
    @Cacheable(cacheNames = "slots", key = "#courtId + ':' + #date")
    public List<Timeslot> listAvailable(Long courtId, LocalDate date) {
        if (date.isBefore(LocalDate.now())) {
            return java.util.Collections.emptyList();
        }

        List<Timeslot> slots = list(
                new LambdaQueryWrapper<Timeslot>().eq(Timeslot::getCourtId, courtId).eq(Timeslot::getDate, date)
                        .eq(Timeslot::getStatus, 1));
        if (!slots.isEmpty())
            return slots;

        Court court = courtService.getById(courtId);
        if (court == null)
            return slots;
        Venue venue = venueService.getById(court.getVenueId());
        LocalTime open = venue != null && venue.getOpenTime() != null ? venue.getOpenTime() : LocalTime.of(8, 0);
        LocalTime close = venue != null && venue.getCloseTime() != null ? venue.getCloseTime() : LocalTime.of(22, 0);
        BigDecimal price = venue != null && venue.getPricePerHour() != null ? venue.getPricePerHour()
                : new BigDecimal("80");

        LocalTime t = open;
        while (t.isBefore(close)) {
            LocalTime end = t.plusHours(1);
            Timeslot ts = new Timeslot();
            ts.setCourtId(courtId);
            ts.setDate(date);
            ts.setStartTime(t);
            ts.setEndTime(end.isAfter(close) ? close : end);
            ts.setPrice(price);
            ts.setStatus(1);
            try {
                save(ts);
            } catch (Exception ignore) {
            }
            t = end;
        }
        return list(new LambdaQueryWrapper<Timeslot>().eq(Timeslot::getCourtId, courtId).eq(Timeslot::getDate, date)
                .eq(Timeslot::getStatus, 1));
    }

    @Override
    @CacheEvict(cacheNames = "slots", allEntries = true)
    public boolean lockSlot(Long id) {
        // Optimistic lock: update only if status is 1 (Available)
        // Set status to 2 (Booked)
        return update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Timeslot>()
                .set(Timeslot::getStatus, 2)
                .eq(Timeslot::getId, id)
                .eq(Timeslot::getStatus, 1));
    }

    @Override
    @CacheEvict(cacheNames = "slots", allEntries = true)
    public void unlockSlot(Long id) {
        update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Timeslot>()
                .set(Timeslot::getStatus, 1)
                .eq(Timeslot::getId, id));
    }
}
