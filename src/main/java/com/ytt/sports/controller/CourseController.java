package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Course;
import com.ytt.sports.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
  private final CourseService courseService;
  public CourseController(CourseService courseService) { this.courseService = courseService; }

  @GetMapping
  public IPage<Course> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
    return courseService.page(new Page<>(page, size));
  }

  @GetMapping("/{id}")
  public Course detail(@PathVariable Long id) { return courseService.getById(id); }

  @GetMapping("/recommended")
  public List<Course> recommended() { return courseService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Course>().orderByDesc(Course::getUnlockCount).last("limit 5")); }
}
