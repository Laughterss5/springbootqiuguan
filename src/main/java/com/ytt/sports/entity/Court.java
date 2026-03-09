package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("court")
public class Court extends BaseEntity {
    private Long venueId;
    private String name;
    private String type;
    private Integer status;
}
