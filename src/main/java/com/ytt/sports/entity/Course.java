package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("course")
public class Course extends BaseEntity {
  private String title;
  private String cover;
  private java.math.BigDecimal price;
  private String coachName;
  private Integer unlockCount;
  @TableField(value = "`desc`")
  private String desc;
  private String videoUrl;
}
