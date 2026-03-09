package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("login_log")
public class LoginLog extends BaseEntity {
  private Long userId;
  private String username;
  private String ip;
  private String status; // SUCCESS/FAIL
  private String message;
  private LocalDateTime time;
}
