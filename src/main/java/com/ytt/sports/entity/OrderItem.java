package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("order_item")
public class OrderItem extends BaseEntity {
  private Long orderId;
  private Long goodsId;
  private BigDecimal price;
  private Integer quantity;
}
