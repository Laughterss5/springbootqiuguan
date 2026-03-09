package com.ytt.sports.controller;

import com.ytt.sports.entity.RuleConfig;
import com.ytt.sports.service.RuleService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rules")
public class RuleController {
  private final RuleService ruleService;
  public RuleController(RuleService ruleService) { this.ruleService = ruleService; }

  @GetMapping("/current")
  public RuleConfig current() { return ruleService.current(); }
}
