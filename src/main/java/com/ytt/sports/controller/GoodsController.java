package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ytt.sports.entity.Goods;
import com.ytt.sports.service.GoodsService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;

@RestController
@RequestMapping("/api/goods")
public class GoodsController {
  private final GoodsService goodsService;

  public GoodsController(GoodsService goodsService) {
    this.goodsService = goodsService;
  }

  @GetMapping("/{id}")
  public Goods detail(@PathVariable Long id) {
    return goodsService.getById(id);
  }

  @GetMapping
  public com.baomidou.mybatisplus.core.metadata.IPage<Goods> list(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String category) {
    QueryWrapper<Goods> query = new QueryWrapper<>();
    if (StringUtils.hasText(q)) {
      query.like("name", q);
    }
    if (StringUtils.hasText(category)) {
      query.eq("category", category);
    }
    return goodsService.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size), query);
  }

  @GetMapping("/categories")
  public List<Map<String, String>> getCategories() {
    // Get distinct categories
    return goodsService.list().stream()
        .map(Goods::getCategory)
        .filter(StringUtils::hasText)
        .distinct()
        .map(c -> {
          Map<String, String> map = new HashMap<>();
          map.put("id", c);
          map.put("name", c);
          return map;
        })
        .collect(Collectors.toList());
  }
}
