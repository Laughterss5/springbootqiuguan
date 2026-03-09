package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification extends BaseEntity {
  private Long userId;
  private String type;
  private String content;
  private LocalDateTime sentAt;
}
