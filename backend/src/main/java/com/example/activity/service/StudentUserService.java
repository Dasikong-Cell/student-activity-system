package com.example.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.activity.common.R;
import com.example.activity.entity.User;

import java.util.Map;

public interface StudentUserService extends IService<User> {

    R<Map<String, Object>> login(String username, String password);

    R<User> register(User user);
}
