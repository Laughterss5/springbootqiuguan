package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Course;
import com.ytt.sports.service.CourseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/courses")
public class AdminCourseController {
  private final CourseService courseService;
  public AdminCourseController(CourseService courseService) { this.courseService = courseService; }

  @GetMapping
  public IPage<Course> list(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) String q) {
    LambdaQueryWrapper<Course> w = new LambdaQueryWrapper<>();
    if (q != null && !q.isEmpty()) w.like(Course::getTitle, q).or().like(Course::getCoachName, q);
    return courseService.page(new Page<>(page, size), w);
  }

  @PostMapping
  public Course create(@RequestBody Course body) { courseService.save(body); return body; }

  @PutMapping("/{id}")
  public Course update(@PathVariable Long id, @RequestBody Course body) { body.setId(id); courseService.updateById(body); return body; }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) { courseService.removeById(id); }
}

