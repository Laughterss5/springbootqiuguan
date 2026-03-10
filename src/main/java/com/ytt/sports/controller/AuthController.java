package com.ytt.sports.controller;

import com.ytt.sports.entity.User;
import com.ytt.sports.security.JwtTokenProvider;
import com.ytt.sports.service.UserService;
import javax.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Collections;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.time.Instant;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {
  private final UserService userService;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenProvider jwtTokenProvider;
  private final com.ytt.sports.service.AuthService authService;

  public AuthController(UserService userService, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider,
      com.ytt.sports.service.AuthService authService) {
    this.userService = userService;
    this.passwordEncoder = passwordEncoder;
    this.jwtTokenProvider = jwtTokenProvider;
    this.authService = authService;
  }

  private static final ConcurrentHashMap<String, CaptchaEntry> CAPTCHA = new ConcurrentHashMap<>();
  private static final long CAPTCHA_TTL_MS = 5 * 60 * 1000;
  private static final String CAPTCHA_SECRET = "captcha-secret-2025";
  private static final ConcurrentHashMap<String, java.util.Deque<Long>> CAPTCHA_REQS = new ConcurrentHashMap<>();
  private static final ConcurrentHashMap<String, FailInfo> FAILS = new ConcurrentHashMap<>();

  private static class CaptchaEntry {
    String codeHash;
    long expireAt;

    CaptchaEntry(String codeHash, long expireAt) {
      this.codeHash = codeHash;
      this.expireAt = expireAt;
    }
  }

  private static class FailInfo {
    int count;
    long lastReset;
    long lockUntil;
  }

  @GetMapping("/captcha")
  public Map<String, String> captcha(javax.servlet.http.HttpServletRequest request) {
    String ip = clientIp(request);
    java.util.Deque<Long> q = CAPTCHA_REQS.computeIfAbsent(ip, k -> new java.util.ArrayDeque<>());
    long now = System.currentTimeMillis();
    while (!q.isEmpty() && now - q.peekFirst() > 60_000)
      q.pollFirst();
    if (q.size() >= 10)
      throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "获取验证码过于频繁，请稍后重试");
    q.addLast(now);

    String code = randomCode(4);
    String id = UUID.randomUUID().toString();
    long expire = Instant.now().toEpochMilli() + CAPTCHA_TTL_MS;
    CAPTCHA.put(id, new CaptchaEntry(md5(code.toLowerCase()), expire));
    long ts = System.currentTimeMillis() / 1000;
    String sig = md5(id + CAPTCHA_SECRET + ts);
    java.util.HashMap<String, String> m = new java.util.HashMap<>();
    m.put("id", id);
    // Use PNG captcha instead of SVG for better compatibility and security
    m.put("image", renderBase64(code));
    m.put("ts", String.valueOf(ts));
    m.put("sig", sig);
    return m;
  }

  private boolean verifyCaptcha(String id, String code, String ts, String sig,
      javax.servlet.http.HttpServletRequest request) {
    String ip = clientIp(request);
    long now = System.currentTimeMillis();

    if (id == null || code == null)
      return false;
    if (ts == null || sig == null) {
      return verifyCaptchaLegacy(id, code, now);
    }
    long tsNum;
    try {
      tsNum = Long.parseLong(ts);
    } catch (Exception ex) {
      return false;
    }
    if (Math.abs(now / 1000 - tsNum) > 300)
      return false;
    String expectSig = md5(id + CAPTCHA_SECRET + tsNum);
    if (!expectSig.equals(sig))
      return false;

    CaptchaEntry e = CAPTCHA.get(id);
    if (e == null)
      return false;
    if (Instant.now().toEpochMilli() > e.expireAt) {
      CAPTCHA.remove(id);
      return false;
    }
    boolean ok = e.codeHash.equals(md5(code.toLowerCase()));
    if (ok) {
      CAPTCHA.remove(id);
      return true;
    }
    return false;
  }

  private boolean verifyCaptchaLegacy(String id, String code, long now) {
    CaptchaEntry e = CAPTCHA.get(id);
    if (e == null)
      return false;
    if (Instant.now().toEpochMilli() > e.expireAt) {
      CAPTCHA.remove(id);
      return false;
    }
    boolean ok = e.codeHash.equals(md5(code.toLowerCase()));
    if (ok) {
      CAPTCHA.remove(id);
      return true;
    }
    return false;
  }

  private String randomCode(int len) {
    String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    StringBuilder sb = new StringBuilder();
    java.util.concurrent.ThreadLocalRandom r = java.util.concurrent.ThreadLocalRandom.current();
    for (int i = 0; i < len; i++)
      sb.append(chars.charAt(r.nextInt(chars.length())));
    return sb.toString();
  }

  private String renderBase64(String code) {
    int w = 140, h = 48;
    BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = img.createGraphics();
    g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, w, h);
    g.setColor(new Color(30, 41, 59));
    g.drawRect(0, 0, w - 1, h - 1);
    for (int i = 0; i < 10; i++) {
      g.setColor(new Color(209, 213, 219));
      g.setStroke(new java.awt.BasicStroke(1.5f));
      g.drawLine(rnd(w), rnd(h), rnd(w), rnd(h));
    }
    for (int i = 0; i < 20; i++) {
      g.setColor(new Color(229, 231, 235));
      int x = rnd(w), y = rnd(h);
      g.fillOval(x, y, 2, 2);
    }
    g.setFont(new Font("Arial", Font.BOLD, 28));
    int x = 18;
    for (int i = 0; i < code.length(); i++) {
      char ch = code.charAt(i);
      double angle = (java.util.concurrent.ThreadLocalRandom.current().nextDouble() - 0.5) * 0.5;
      g.setColor(new Color(17, 24, 39));
      g.rotate(angle, x, 30);
      g.drawString(String.valueOf(ch), x, 32);
      g.rotate(-angle, x, 30);
      x += 26;
    }
    g.dispose();
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try {
      ImageIO.write(img, "png", baos);
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
    return Base64.getEncoder().encodeToString(baos.toByteArray());
  }

  private int rnd(int bound) {
    return java.util.concurrent.ThreadLocalRandom.current().nextInt(bound);
  }

  private String renderSvgDataUrl(String code) {
    String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"140\" height=\"48\"><rect width=\"100%\" height=\"100%\" fill=\"#ffffff\"/><text x=\"50%\" y=\"50%\" dominant-baseline=\"middle\" text-anchor=\"middle\" font-family=\"Arial, sans-serif\" font-size=\"24\" fill=\"#111827\">"
        + code + "</text></svg>";
    String b64 = Base64.getEncoder().encodeToString(svg.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    return "data:image/svg+xml;base64," + b64;
  }

  private static String md5(String s) {
    try {
      java.security.MessageDigest d = java.security.MessageDigest.getInstance("MD5");
      byte[] b = d.digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte x : b)
        sb.append(String.format("%02x", x));
      return sb.toString();
    } catch (Exception e) {
      return s;
    }
  }

  private String clientIp(javax.servlet.http.HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    if (ip == null || ip.isEmpty())
      ip = request.getRemoteAddr();
    return ip;
  }

  @PostMapping("/register")
  public User register(@RequestParam @NotBlank String username, @RequestParam @NotBlank String password,
      @RequestParam(required = false) String captchaId, @RequestParam(required = false) String captchaCode,
      @RequestParam(required = false) String captchaTs, @RequestParam(required = false) String captchaSig,
      javax.servlet.http.HttpServletRequest request) {
    if (!verifyCaptcha(captchaId, captchaCode, captchaTs, captchaSig, request))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "验证码错误或过期");
    User exists = userService.findByUsername(username);
    if (exists != null)
      return exists;
    User u = new User();
    u.setUsername(username);
    u.setPasswordHash(passwordEncoder.encode(password));
    u.setRole("ROLE_USER");
    u.setStatus(1);
    userService.save(u);
    return u;
  }

  @PostMapping("/login")
  public Map<String, Object> login(@RequestParam @NotBlank String username, @RequestParam @NotBlank String password,
      @RequestParam(required = false) String captchaId, @RequestParam(required = false) String captchaCode,
      @RequestParam(required = false) String captchaTs, @RequestParam(required = false) String captchaSig,
      javax.servlet.http.HttpServletRequest request) {
    if (!verifyCaptcha(captchaId, captchaCode, captchaTs, captchaSig, request))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "验证码错误或过期");
    String ip = request.getHeader("X-Forwarded-For");
    if (ip == null)
      ip = request.getRemoteAddr();
    String token = authService.login(username, password, ip);
    User user = userService.findByUsername(username);
    Map<String, Object> res = new java.util.HashMap<>();
    res.put("token", token);
    res.put("user", user);
    return res;
  }
}
