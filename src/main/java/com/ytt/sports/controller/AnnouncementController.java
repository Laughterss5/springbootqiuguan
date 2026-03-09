package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Announcement;
import com.ytt.sports.service.AnnouncementService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {
  private final AnnouncementService announcementService;

  public AnnouncementController(AnnouncementService announcementService) {
    this.announcementService = announcementService;
  }

  @GetMapping
  public IPage<Announcement> list(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String q) {
    Page<Announcement> p = new Page<>(page, size);
    LambdaQueryWrapper<Announcement> w = new LambdaQueryWrapper<>();
    if (q != null && !q.isEmpty()) w.like(Announcement::getTitle, q);
    w.orderByDesc(Announcement::getId);
    return announcementService.page(p, w);
  }
}
