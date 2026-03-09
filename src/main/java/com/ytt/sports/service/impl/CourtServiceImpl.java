package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Court;
import com.ytt.sports.mapper.CourtMapper;
import com.ytt.sports.service.CourtService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourtServiceImpl extends ServiceImpl<CourtMapper, Court> implements CourtService {
    @Override
    public List<Court> listByVenue(Long venueId) {
        return list(new LambdaQueryWrapper<Court>().eq(Court::getVenueId, venueId));
    }
}
