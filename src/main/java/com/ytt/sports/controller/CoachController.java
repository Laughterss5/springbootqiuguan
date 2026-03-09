package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Coach;
import com.ytt.sports.entity.CoachAppointment;
import com.ytt.sports.entity.User;
import com.ytt.sports.entity.Venue;
import com.ytt.sports.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coaches")
public class CoachController {
  private final CoachService coachService;
  private final CoachAppointmentService coachAppointmentService;
  private final UserService userService;
  private final VenueCoachService venueCoachService;
  private final VenueService venueService;

  public CoachController(CoachService coachService, CoachAppointmentService coachAppointmentService,
      UserService userService, VenueCoachService venueCoachService, VenueService venueService) {
    this.coachService = coachService;
    this.coachAppointmentService = coachAppointmentService;
    this.userService = userService;
    this.venueCoachService = venueCoachService;
    this.venueService = venueService;
  }

  @GetMapping
  public IPage<Coach> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
    return coachService.page(new Page<>(page, size));
  }

  @GetMapping("/{id}")
  public Coach detail(@PathVariable Long id) {
    return coachService.getById(id);
  }

  @GetMapping("/{id}/venues")
  public List<Venue> venues(@PathVariable Long id) {
    List<Long> ids = venueCoachService.listVenueIdsByCoach(id);
    if (ids.isEmpty())
      return java.util.Collections.emptyList();
    return venueService.listByIds(ids);
  }

  @PostMapping("/{id}/appointments")
  public CoachAppointment appoint(@PathVariable Long id, @RequestBody CoachAppointment body, Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    body.setCoachId(id);
    body.setUserId(u.getId());
    body.setStatus("PENDING");
    coachAppointmentService.save(body);
    return body;
  }
}
