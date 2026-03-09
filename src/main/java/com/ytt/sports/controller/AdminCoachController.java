package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Coach;
import com.ytt.sports.service.CoachService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coaches")
public class AdminCoachController {
  private final CoachService coachService;
  public AdminCoachController(CoachService coachService) { this.coachService = coachService; }

  @GetMapping
  public IPage<Coach> list(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String q) {
    LambdaQueryWrapper<Coach> w = new LambdaQueryWrapper<>();
    if (q != null && !q.isEmpty()) w.like(Coach::getName, q).or().like(Coach::getBio, q);
    return coachService.page(new Page<>(page, size), w);
  }

  @PostMapping
  public Coach create(@RequestBody Coach body) { coachService.save(body); return body; }

  @PutMapping("/{id}")
  public Coach update(@PathVariable Long id, @RequestBody Coach body) { body.setId(id); coachService.updateById(body); return body; }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) { coachService.removeById(id); }
}
