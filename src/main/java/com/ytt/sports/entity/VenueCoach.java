package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("venue_coach")
public class VenueCoach extends BaseEntity {
  private Long venueId;
  private Long coachId;
}
