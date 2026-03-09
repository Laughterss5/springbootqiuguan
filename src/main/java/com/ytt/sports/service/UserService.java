package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.User;

public interface UserService extends IService<User> {
    User findByUsername(String username);
}
