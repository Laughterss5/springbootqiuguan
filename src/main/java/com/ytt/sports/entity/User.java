package com.ytt.sports.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user")
public class User extends BaseEntity {
    private String username;
    private String passwordHash;
    private String phone;
    private String email;
    private String role;
    private Integer status;
    private String avatarBase64;
}
