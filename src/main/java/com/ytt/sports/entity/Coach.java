package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("coach")
public class Coach extends BaseEntity {
  private String name;
  private String avatar;
  private Integer rating;
  private String bio;
}
