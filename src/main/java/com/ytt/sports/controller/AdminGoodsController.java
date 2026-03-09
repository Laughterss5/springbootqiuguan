package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ytt.sports.entity.Goods;
import com.ytt.sports.service.GoodsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/goods")
public class AdminGoodsController {
  private final GoodsService goodsService;
  public AdminGoodsController(GoodsService goodsService) { this.goodsService = goodsService; }

  @GetMapping
  public IPage<Goods> list(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String q) {
    Page<Goods> p = new Page<>(page, size);
    LambdaQueryWrapper<Goods> w = new LambdaQueryWrapper<>();
    if (q != null && !q.isEmpty()) w.like(Goods::getName, q);
    return goodsService.page(p, w);
  }

  @PostMapping
  public Goods create(@RequestBody Goods body) { goodsService.save(body); return body; }

  @PutMapping("/{id}")
  public Goods update(@PathVariable Long id, @RequestBody Goods body) { body.setId(id); goodsService.updateById(body); return body; }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) { goodsService.removeById(id); }
}
