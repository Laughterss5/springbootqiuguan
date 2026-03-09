package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.User;
import com.ytt.sports.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
  private final UserService userService;
  private final PasswordEncoder passwordEncoder;
  public AdminUserController(UserService userService, PasswordEncoder passwordEncoder) { this.userService = userService; this.passwordEncoder = passwordEncoder; }

  @GetMapping
  public IPage<User> list(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String q) {
    LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
    if (q != null && !q.isEmpty()) w.like(User::getUsername, q).or().like(User::getEmail, q).or().like(User::getPhone, q);
    return userService.page(new Page<>(page, size), w);
  }

  @PostMapping
  public User create(@RequestBody User body) {
    if (body.getPasswordHash() == null || body.getPasswordHash().isEmpty()) {
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "密码不能为空");
    }
    body.setPasswordHash(passwordEncoder.encode(body.getPasswordHash()));
    if (body.getRole() == null || body.getRole().isEmpty()) body.setRole("ROLE_USER");
    if (body.getStatus() == null) body.setStatus(1);
    userService.save(body);
    return body;
  }

  @PutMapping("/{id}")
  public User update(@PathVariable Long id, @RequestBody User body) {
    body.setId(id);
    if (body.getPasswordHash() != null && !body.getPasswordHash().isEmpty()) {
      body.setPasswordHash(passwordEncoder.encode(body.getPasswordHash()));
    }
    userService.updateById(body);
    return body;
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) { userService.removeById(id); }
}
