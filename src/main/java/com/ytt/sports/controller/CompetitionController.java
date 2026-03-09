package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Competition;
import com.ytt.sports.service.CompetitionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/competitions")
public class CompetitionController {
  private final CompetitionService competitionService;

  public CompetitionController(CompetitionService competitionService) {
    this.competitionService = competitionService;
  }

  @GetMapping
  public IPage<Competition> list(@RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String status) {
    Page<Competition> p = new Page<>(page, size);
    LambdaQueryWrapper<Competition> w = new LambdaQueryWrapper<>();
    if (status != null && !status.isEmpty())
      w.eq(Competition::getStatus, status);
    w.orderByDesc(Competition::getStartTime);
    return competitionService.page(p, w);
  }

  @GetMapping("/{id}")
  public Competition get(@PathVariable Long id) {
    return competitionService.getById(id);
  }
}
