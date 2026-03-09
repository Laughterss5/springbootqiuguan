package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("reservation")
public class Reservation extends BaseEntity {
  private Long userId;
  private Long timeslotId;
  private BigDecimal amount;
  private String status;
  @TableField(value = "order_no")
  private String orderNo;
  private String qrCode;
  private String customerName;
  private String customerPhone;
  private String note;
  private java.time.LocalDateTime checkedInAt;
  private java.time.LocalDateTime expireAt;

}
