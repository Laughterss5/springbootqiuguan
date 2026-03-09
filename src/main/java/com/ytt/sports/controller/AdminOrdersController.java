package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Order;
import com.ytt.sports.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrdersController {
  private final OrderService orderService;
  public AdminOrdersController(OrderService orderService) { this.orderService = orderService; }

  @GetMapping
  public IPage<Order> list(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String status,
                           @RequestParam(required = false) Long userId) {
    Page<Order> p = new Page<>(page, size);
    LambdaQueryWrapper<Order> w = new LambdaQueryWrapper<>();
    if (status != null && !status.isEmpty()) w.eq(Order::getStatus, status);
    if (userId != null) w.eq(Order::getUserId, userId);
    w.orderByDesc(Order::getId);
    return orderService.page(p, w);
  }

  @PostMapping("/{id}/ship")
  public Order ship(@PathVariable Long id) {
    Order o = orderService.getById(id);
    if (o == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "订单不存在");
    if (!"PAID".equals(o.getStatus())) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "未支付订单不可发货");
    o.setStatus("SHIPPED");
    orderService.updateById(o);
    return o;
  }
}
