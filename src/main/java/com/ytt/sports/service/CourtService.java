package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Court;

import java.util.List;

public interface CourtService extends IService<Court> {
    List<Court> listByVenue(Long venueId);
}
