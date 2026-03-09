package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Notification;

public interface NotificationService extends IService<Notification> {
  void send(Long userId, String type, String content);
}
