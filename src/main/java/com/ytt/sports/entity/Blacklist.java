package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("blacklist")
public class Blacklist extends BaseEntity {
  private Long userId;
  private String reason;
  private LocalDateTime until;
}
