package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.RuleConfig;

public interface RuleService extends IService<RuleConfig> {
  RuleConfig current();
}
