package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.RuleConfig;
import com.ytt.sports.mapper.RuleConfigMapper;
import com.ytt.sports.service.RuleService;
import org.springframework.stereotype.Service;

@Service
public class RuleServiceImpl extends ServiceImpl<RuleConfigMapper, RuleConfig> implements RuleService {
  @Override
  public RuleConfig current() {
    RuleConfig cfg = getOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RuleConfig>().last("limit 1"));
    if (cfg == null) {
      cfg = new RuleConfig();
      cfg.setEarliestDaysAhead(14);
      cfg.setCancelMinHours(2);
      cfg.setPaymentTimeoutMinutes(15);
    }
    return cfg;
  }
}
