package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.VenueCoach;
import com.ytt.sports.mapper.VenueCoachMapper;
import com.ytt.sports.service.VenueCoachService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VenueCoachServiceImpl extends ServiceImpl<VenueCoachMapper, VenueCoach> implements VenueCoachService {
  @Override
  public List<Long> listCoachIdsByVenue(Long venueId) {
    return list(new LambdaQueryWrapper<VenueCoach>().eq(VenueCoach::getVenueId, venueId))
        .stream().map(VenueCoach::getCoachId).collect(Collectors.toList());
  }

  @Override
  public List<Long> listVenueIdsByCoach(Long coachId) {
    return list(new LambdaQueryWrapper<VenueCoach>().eq(VenueCoach::getCoachId, coachId))
        .stream().map(VenueCoach::getVenueId).collect(Collectors.toList());
  }
}
