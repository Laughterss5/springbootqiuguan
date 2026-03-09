package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Wallet;

import java.math.BigDecimal;

public interface WalletService extends IService<Wallet> {
  Wallet getOrCreate(Long userId);
  Wallet recharge(Long userId, BigDecimal amount);
  void deduct(Long userId, BigDecimal amount);

  Wallet getMyWallet(Long userId);
}
