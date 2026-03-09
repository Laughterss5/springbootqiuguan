package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("competition")
public class Competition extends BaseEntity {
  private String title;
  private String description;
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private String location;
  private String status; // UPCOMING, ONGOING, FINISHED
  private String cover;
}
