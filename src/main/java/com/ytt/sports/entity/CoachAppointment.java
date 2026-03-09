package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("coach_appointment")
public class CoachAppointment extends BaseEntity {
  private Long userId;
  private Long coachId;
  private LocalDateTime startTime;
  private String note;
  private String status;
}
