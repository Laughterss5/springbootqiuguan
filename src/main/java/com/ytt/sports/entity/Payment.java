package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment")
public class Payment extends BaseEntity {
    private Long reservationId;
    private String method;
    private BigDecimal amount;
    private String status;
    private String transactionNo;
    private LocalDateTime paidAt;
}
