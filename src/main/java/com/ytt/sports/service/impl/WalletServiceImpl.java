package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Wallet;
import com.ytt.sports.mapper.WalletMapper;
import com.ytt.sports.service.WalletService;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class WalletServiceImpl extends ServiceImpl<WalletMapper, Wallet> implements WalletService {

  @Override
  public Wallet getOrCreate(Long userId) {
    Wallet w = getOne(new LambdaQueryWrapper<Wallet>().eq(Wallet::getUserId, userId));
    if (w == null) {
      w = new Wallet();
      w.setUserId(userId);
      w.setBalance(BigDecimal.ZERO);
      save(w);
    }
    return w;
  }

  @Override
  public Wallet recharge(Long userId, BigDecimal amount) {
    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
          "充值金额必须大于0");
    }
    // Ensure wallet exists
    getOrCreate(userId);

    // Atomic update
    boolean success = update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Wallet>()
        .setSql("balance = balance + " + amount)
        .eq(Wallet::getUserId, userId));

    if (!success) {
      throw new org.springframework.web.server.ResponseStatusException(
          org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "充值失败");
    }
    return getOrCreate(userId);
  }

  @Override
  public void deduct(Long userId, BigDecimal amount) {
    // Ensure wallet exists
    getOrCreate(userId);

    // Atomic update with check
    boolean success = update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Wallet>()
        .setSql("balance = balance - " + amount)
        .eq(Wallet::getUserId, userId)
        .ge(Wallet::getBalance, amount));

    if (!success) {
      throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
          "余额不足");
    }
  }

  @Override
  public Wallet getMyWallet(Long userI) {
    return getOne(new LambdaQueryWrapper<Wallet>().eq(Wallet::getUserId, userI));
  }
}
