package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
@TableName("venue")
public class Venue extends BaseEntity {
    private String name;
    private String address;
    private String description;
    private LocalTime openTime;
    private LocalTime closeTime;
    private BigDecimal pricePerHour;
    private Integer status;
}
