package com.ytt.sports.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ytt.sports.entity.Order;
import com.ytt.sports.service.OrderService;
import com.ytt.sports.service.VenueService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/metrics")
public class AdminMetricsController {
  private final VenueService venueService;
  private final OrderService orderService;

  public AdminMetricsController(VenueService venueService, OrderService orderService) {
    this.venueService = venueService;
    this.orderService = orderService;
  }

  @GetMapping("/venues/count")
  public Map<String, Object> venueCount() {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("count", venueService.count());
    return m;
  }

  @GetMapping("/orders/last7days")
  public Map<String, Object> last7daysOrders() {
    Map<String, Object> m = new LinkedHashMap<>();
    LocalDate today = LocalDate.now();
    for (int i = 6; i >= 0; i--) {
      LocalDate d = today.minusDays(i);
      BigDecimal sum = orderService.list(new LambdaQueryWrapper<Order>().like(Order::getCreatedAt, d.toString())).stream()
          .map(Order::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
      m.put(d.toString(), sum);
    }
    return m;
  }
}
