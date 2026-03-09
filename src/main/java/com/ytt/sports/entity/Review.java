package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("review")
public class Review extends BaseEntity {
    private Long userId;
    private Long venueId;
    private Long reservationId;
    private Integer rating;
    private String comment;
}
