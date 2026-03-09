package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("orders")
public class Order extends BaseEntity {
  private Long userId;
  private BigDecimal amount;
  private String status; // CREATED/PAID
}
