package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Venue;
import com.ytt.sports.service.VenueService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/venues")
public class AdminVenueController {
  private final VenueService venueService;
  public AdminVenueController(VenueService venueService) { this.venueService = venueService; }

  @GetMapping
  public IPage<Venue> list(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String q) {
    LambdaQueryWrapper<Venue> w = new LambdaQueryWrapper<>();
    if (q != null && !q.isEmpty()) w.like(Venue::getName, q).or().like(Venue::getAddress, q);
    return venueService.page(new Page<>(page, size), w);
  }

  @PostMapping
  public Venue create(@RequestBody Venue body) { venueService.save(body); return body; }

  @PutMapping("/{id}")
  public Venue update(@PathVariable Long id, @RequestBody Venue body) { body.setId(id); venueService.updateById(body); return body; }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) { venueService.removeById(id); }
}

