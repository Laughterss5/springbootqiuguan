package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Venue;

import java.util.List;

public interface VenueService extends IService<Venue> {
    List<Venue> listAll();
}
