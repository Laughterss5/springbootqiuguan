package com.ytt.sports.controller;

import com.ytt.sports.entity.Venue;
import com.ytt.sports.entity.Coach;
import com.ytt.sports.service.VenueService;
import com.ytt.sports.service.VenueCoachService;
import com.ytt.sports.service.CoachService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venues")
public class VenueController {
    private final VenueService venueService;
    private final VenueCoachService venueCoachService;
    private final CoachService coachService;

    public VenueController(VenueService venueService, VenueCoachService venueCoachService, CoachService coachService) {
        this.venueService = venueService;
        this.venueCoachService = venueCoachService;
        this.coachService = coachService;
    }

    @GetMapping("/ranking")
    public java.util.List<Venue> ranking() {
        // Return random 5 venues for demo (mock ranking)
        return venueService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Venue>()
            .last("ORDER BY RAND() LIMIT 5"));
    }

  @GetMapping
  public List<Venue> list() {
    return venueService.listAll();
  }

  @GetMapping("/search")
  public com.baomidou.mybatisplus.core.metadata.IPage<Venue> search(@RequestParam(required = false) String q,
                                               @RequestParam(required = false) java.math.BigDecimal maxPrice,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<Venue> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
    com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Venue> w = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
    if (q != null && !q.isEmpty()) {
      w.like(Venue::getName, q).or().like(Venue::getAddress, q);
    }
    if (maxPrice != null) w.le(Venue::getPricePerHour, maxPrice);
    w.orderByAsc(Venue::getId);
    return venueService.page(p, w);
  }

    @GetMapping("/{id}")
    public Venue get(@PathVariable Long id) {
        return venueService.getById(id);
    }

    @GetMapping("/{id}/coaches")
    public java.util.List<Coach> coaches(@PathVariable Long id) {
        java.util.List<Long> ids = venueCoachService.listCoachIdsByVenue(id);
        if (ids.isEmpty()) return java.util.Collections.emptyList();
        return coachService.listByIds(ids);
    }

    @PostMapping
    public Venue create(@RequestBody Venue v) {
        venueService.save(v);
        return v;
    }

    @PutMapping("/{id}")
    public Venue update(@PathVariable Long id, @RequestBody Venue v) {
        v.setId(id);
        venueService.updateById(v);
        return v;
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        venueService.removeById(id);
    }
}
