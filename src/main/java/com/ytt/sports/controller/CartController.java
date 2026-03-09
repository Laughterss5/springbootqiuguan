package com.ytt.sports.controller;

import com.ytt.sports.entity.CartItem;
import com.ytt.sports.entity.User;
import com.ytt.sports.service.CartService;
import com.ytt.sports.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
  private final CartService cartService;
  private final UserService userService;
  public CartController(CartService cartService, UserService userService) { this.cartService = cartService; this.userService = userService; }

  @PostMapping("/items")
  public void add(@RequestParam Long goodsId, @RequestParam(defaultValue = "1") Integer quantity, Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    cartService.addItem(u.getId(), goodsId, quantity);
  }

  @GetMapping
  public List<CartItem> list(Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    return cartService.listByUser(u.getId());
  }

  @DeleteMapping
  public void clear(Authentication auth) {
    User u = userService.findByUsername(auth.getName());
    cartService.clear(u.getId());
  }
}
