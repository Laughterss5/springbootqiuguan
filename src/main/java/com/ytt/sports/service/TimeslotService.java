package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Timeslot;

import java.time.LocalDate;
import java.util.List;

public interface TimeslotService extends IService<Timeslot> {
    List<Timeslot> listAvailable(Long courtId, LocalDate date);

    boolean lockSlot(Long id);

    void unlockSlot(Long id);
}
