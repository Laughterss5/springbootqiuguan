package com.ytt.sports.controller;

import com.ytt.sports.entity.VenueCoach;
import com.ytt.sports.service.VenueCoachService;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/venues")
public class AdminVenueCoachController {
  private final VenueCoachService venueCoachService;
  public AdminVenueCoachController(VenueCoachService venueCoachService) { this.venueCoachService = venueCoachService; }

  @PostMapping("/{venueId}/coaches/{coachId}")
  public Map<String,Object> add(@PathVariable Long venueId, @PathVariable Long coachId) {
    VenueCoach vc = new VenueCoach(); vc.setVenueId(venueId); vc.setCoachId(coachId); venueCoachService.save(vc);
    return Collections.singletonMap("ok", true);
  }

  @DeleteMapping("/{venueId}/coaches/{coachId}")
  public Map<String,Object> remove(@PathVariable Long venueId, @PathVariable Long coachId) {
    venueCoachService.remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<VenueCoach>().eq(VenueCoach::getVenueId, venueId).eq(VenueCoach::getCoachId, coachId));
    return Collections.singletonMap("ok", true);
  }
}
