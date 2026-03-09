package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("rule_config")
public class RuleConfig extends BaseEntity {
  private Integer earliestDaysAhead;
  private Integer cancelMinHours;
  private Integer paymentTimeoutMinutes;
}
