package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Notification;
import com.ytt.sports.mapper.NotificationMapper;
import com.ytt.sports.service.NotificationService;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {
  @Override
  public void send(Long userId, String type, String content) {
    Notification n = new Notification();
    n.setUserId(userId);
    n.setType(type);
    n.setContent(content);
    n.setSentAt(java.time.LocalDateTime.now());
    save(n);
  }
}
