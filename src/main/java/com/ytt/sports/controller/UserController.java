package com.ytt.sports.controller;

import com.ytt.sports.entity.User;
import com.ytt.sports.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
public class UserController {
  private final UserService userService;
  private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

  public UserController(UserService userService,
      org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
    this.userService = userService;
    this.passwordEncoder = passwordEncoder;
  }

  @GetMapping
  public User me(Authentication auth) {
    return userService.findByUsername(auth.getName());
  }

  @PutMapping
  public User update(@RequestBody User body, Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    if (u == null)
      return null;
    // Allow updating username if provided and not empty
    if (body.getUsername() != null && !body.getUsername().isEmpty() && !body.getUsername().equals(u.getUsername())) {
      // Check if new username exists
      if (userService.findByUsername(body.getUsername()) != null) {
        throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
            "用户名已存在");
      }
      u.setUsername(body.getUsername());
    }
    u.setPhone(body.getPhone());
    u.setEmail(body.getEmail());
    userService.updateById(u);
    return u;
  }

  @PostMapping("/password")
  public void updatePassword(@RequestBody java.util.Map<String, String> body, Authentication auth) {
    String oldPwd = body.get("oldPassword");
    String newPwd = body.get("newPassword");
    if (oldPwd == null || newPwd == null)
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
          "参数错误");

    User u = userService.findByUsername(auth.getName());
    if (!passwordEncoder.matches(oldPwd, u.getPasswordHash())) {
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
          "旧密码错误");
    }
    u.setPasswordHash(passwordEncoder.encode(newPwd));
    userService.updateById(u);
  }

  @PostMapping("/avatar")
  public void updateAvatar(@RequestBody java.util.Map<String, String> body, Authentication auth) {
    String base64 = body.get("avatar");
    if (base64 == null)
      return;
    User u = userService.findByUsername(auth.getName());
    u.setAvatarBase64(base64);
    userService.updateById(u);
  }

  @GetMapping("/avatar")
  public java.util.Map<String, String> getAvatar(Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    java.util.Map<String, String> res = new java.util.HashMap<>();
    res.put("avatarBase64", u.getAvatarBase64());
    return res;
  }
}
