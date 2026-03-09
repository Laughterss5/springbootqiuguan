package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Order;
import com.ytt.sports.entity.OrderItem;
import com.ytt.sports.entity.User;
import com.ytt.sports.mapper.OrderItemMapper;
import com.ytt.sports.service.GoodsService;
import com.ytt.sports.service.OrderService;
import com.ytt.sports.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderService orderService;
  private final UserService userService;
  private final OrderItemMapper orderItemMapper;
  private final GoodsService goodsService;
  public OrderController(OrderService orderService, UserService userService, OrderItemMapper orderItemMapper, GoodsService goodsService) { this.orderService = orderService; this.userService = userService; this.orderItemMapper = orderItemMapper; this.goodsService = goodsService; }

  @PostMapping
  public Order create(Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    return orderService.createFromCart(u.getId());
  }

  @PostMapping("/{id}/pay")
  public void pay(@PathVariable Long id) { orderService.pay(id); }

  @GetMapping("/me")
  public IPage<Order> my(Authentication auth, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
    User u = userService.findByUsername(auth.getName());
    return orderService.page(new Page<>(page, size), new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>().eq(Order::getUserId, u.getId()).orderByDesc(Order::getId));
  }

  @GetMapping("/{id}/items")
  public List<Map<String,Object>> items(@PathVariable Long id) {
    List<OrderItem> list = orderItemMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));
    List<Map<String,Object>> out = new ArrayList<>();
    for (OrderItem oi : list) {
      Map<String,Object> m = new HashMap<>();
      m.put("goodsId", oi.getGoodsId());
      m.put("name", goodsService.getById(oi.getGoodsId()) != null ? goodsService.getById(oi.getGoodsId()).getName() : "");
      m.put("price", oi.getPrice());
      m.put("quantity", oi.getQuantity());
      out.add(m);
    }
    return out;
  }
}
