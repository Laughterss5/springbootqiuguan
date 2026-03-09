package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("wallet")
public class Wallet extends BaseEntity {
  private Long userId;
  private BigDecimal balance;
}
