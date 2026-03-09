package com.ytt.sports.service.impl;

import com.ytt.sports.entity.LoginLog;
import com.ytt.sports.entity.User;
import com.ytt.sports.mapper.LoginLogMapper;
import com.ytt.sports.security.JwtTokenProvider;
import com.ytt.sports.service.AuthService;
import com.ytt.sports.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {
  private final UserService userService;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenProvider jwtTokenProvider;
  private final LoginLogMapper loginLogMapper;

  public AuthServiceImpl(UserService userService, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider, LoginLogMapper loginLogMapper) {
    this.userService = userService;
    this.passwordEncoder = passwordEncoder;
    this.jwtTokenProvider = jwtTokenProvider;
    this.loginLogMapper = loginLogMapper;
  }

  @Override
  public String login(String username, String password, String ip) {
    User u = userService.findByUsername(username);
    if (u == null || u.getStatus() != null && u.getStatus() == 0) {
      record(username, u == null ? null : u.getId(), ip, "FAIL", "USER_NOT_FOUND_OR_DISABLED");
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
    }
    String stored = u.getPasswordHash();
    boolean bcrypt = stored != null && (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$"));
    boolean ok = bcrypt ? passwordEncoder.matches(password, stored) : password.equals(stored);
    if (!ok) {
      record(username, u.getId(), ip, "FAIL", "BAD_CREDENTIALS");
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
    }
    String token = jwtTokenProvider.generateToken(username);
    record(username, u.getId(), ip, "SUCCESS", "LOGIN_OK");
    return token;
  }

  private void record(String username, Long userId, String ip, String status, String message) {
    LoginLog log = new LoginLog();
    log.setUserId(userId);
    log.setUsername(username);
    log.setIp(ip);
    log.setStatus(status);
    log.setMessage(message);
    log.setTime(LocalDateTime.now());
    loginLogMapper.insert(log);
  }
}
