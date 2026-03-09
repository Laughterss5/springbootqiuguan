package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("cart_item")
public class CartItem extends BaseEntity {
  private Long userId;
  private Long goodsId;
  private Integer quantity;
}
