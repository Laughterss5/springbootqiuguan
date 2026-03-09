package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.VenueCoach;

import java.util.List;

public interface VenueCoachService extends IService<VenueCoach> {
  List<Long> listCoachIdsByVenue(Long venueId);

  List<Long> listVenueIdsByCoach(Long coachId);
}
