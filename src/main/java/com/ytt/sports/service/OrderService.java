package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Order;

public interface OrderService extends IService<Order> {
  Order createFromCart(Long userId);
  void pay(Long orderId);
}
