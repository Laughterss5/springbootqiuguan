package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Payment;

public interface PaymentService extends IService<Payment> {
    Payment pay(Long reservationId);

    Payment createPending(Long reservationId);

    void refund(Long reservationId);
}
