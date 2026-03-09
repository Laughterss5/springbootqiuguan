package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Blacklist;
import com.ytt.sports.mapper.BlacklistMapper;
import com.ytt.sports.service.BlacklistService;
import org.springframework.stereotype.Service;

@Service
public class BlacklistServiceImpl extends ServiceImpl<BlacklistMapper, Blacklist> implements BlacklistService {
  @Override
  public boolean isBlocked(Long userId) {
    Blacklist b = getOne(new LambdaQueryWrapper<Blacklist>().eq(Blacklist::getUserId, userId)
        .gt(Blacklist::getUntil, java.time.LocalDateTime.now()).last("limit 1"));
    return b != null;
  }
}
