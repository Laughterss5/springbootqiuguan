package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("goods")
public class Goods extends BaseEntity {
  private String name;
  private String category;
  private Integer stock;
  private java.math.BigDecimal price;
  private String cover;
  private String description;
}
