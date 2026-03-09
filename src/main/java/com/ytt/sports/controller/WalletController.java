package com.ytt.sports.controller;

import com.ytt.sports.entity.User;
import com.ytt.sports.entity.Wallet;
import com.ytt.sports.service.UserService;
import com.ytt.sports.service.WalletService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WalletController {
  private final WalletService walletService;
  private final UserService userService;

  public WalletController(WalletService walletService, UserService userService) {
    this.walletService = walletService;
    this.userService = userService;
  }

  @GetMapping("/me/wallet")
  public Map<String,Object> meWallet(org.springframework.security.core.Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    Wallet w = walletService.getOrCreate(u.getId());
    return Collections.singletonMap("balance", w.getBalance());
  }

  @PostMapping("/wallet/recharge")
  public Map<String,Object> recharge(@RequestParam BigDecimal amount, org.springframework.security.core.Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    Wallet w = walletService.recharge(u.getId(), amount);
    return Collections.singletonMap("balance", w.getBalance());
  }
}
