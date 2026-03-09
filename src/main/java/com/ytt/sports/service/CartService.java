package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.CartItem;

import java.util.List;

public interface CartService extends IService<CartItem> {
  void addItem(Long userId, Long goodsId, Integer quantity);
  List<CartItem> listByUser(Long userId);
  void clear(Long userId);
}
