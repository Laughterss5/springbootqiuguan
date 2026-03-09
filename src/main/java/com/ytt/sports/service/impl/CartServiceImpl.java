package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.CartItem;
import com.ytt.sports.mapper.CartItemMapper;
import com.ytt.sports.service.CartService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartServiceImpl extends ServiceImpl<CartItemMapper, CartItem> implements CartService {
  @Override
  public void addItem(Long userId, Long goodsId, Integer quantity) {
    CartItem existing = getOne(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId).eq(CartItem::getGoodsId, goodsId));
    if (existing != null) {
      existing.setQuantity(existing.getQuantity() + (quantity == null ? 1 : quantity));
      updateById(existing);
    } else {
      CartItem ci = new CartItem();
      ci.setUserId(userId);
      ci.setGoodsId(goodsId);
      ci.setQuantity(quantity == null ? 1 : quantity);
      save(ci);
    }
  }

  @Override
  public List<CartItem> listByUser(Long userId) {
    return list(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
  }

  @Override
  public void clear(Long userId) {
    remove(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
  }
}
