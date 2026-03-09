package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Blacklist;

public interface BlacklistService extends IService<Blacklist> {
  boolean isBlocked(Long userId);
}
