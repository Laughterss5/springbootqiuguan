package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.CartItem;
import com.ytt.sports.entity.Goods;
import com.ytt.sports.entity.Order;
import com.ytt.sports.entity.OrderItem;
import com.ytt.sports.mapper.OrderItemMapper;
import com.ytt.sports.mapper.OrderMapper;
import com.ytt.sports.service.CartService;
import com.ytt.sports.service.GoodsService;
import com.ytt.sports.service.OrderService;
import com.ytt.sports.service.WalletService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
  private final CartService cartService;
  private final GoodsService goodsService;
  private final OrderItemMapper orderItemMapper;
  private final WalletService walletService;

  public OrderServiceImpl(CartService cartService, GoodsService goodsService, OrderItemMapper orderItemMapper, WalletService walletService) {
    this.cartService = cartService;
    this.goodsService = goodsService;
    this.orderItemMapper = orderItemMapper;
    this.walletService = walletService;
  }

  @Override
  public Order createFromCart(Long userId) {
    List<CartItem> items = cartService.listByUser(userId);
    BigDecimal total = BigDecimal.ZERO;
    for (CartItem ci : items) {
      Goods g = goodsService.getById(ci.getGoodsId());
      if (g != null) {
        total = total.add(g.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
      }
    }
    Order o = new Order();
    o.setUserId(userId);
    o.setAmount(total);
    o.setStatus("CREATED");
    save(o);
    for (CartItem ci : items) {
      Goods g = goodsService.getById(ci.getGoodsId());
      if (g != null) {
        OrderItem oi = new OrderItem();
        oi.setOrderId(o.getId());
        oi.setGoodsId(g.getId());
        oi.setPrice(g.getPrice());
        oi.setQuantity(ci.getQuantity());
        orderItemMapper.insert(oi);
      }
    }
    cartService.clear(userId);
    return o;
  }

  @Override
  public void pay(Long orderId) {
    Order o = getById(orderId);
    if (o != null) {
      walletService.deduct(o.getUserId(), o.getAmount());
      o.setStatus("PAID");
      updateById(o);
    }
  }
}
