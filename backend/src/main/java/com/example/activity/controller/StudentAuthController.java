package com.example.activity.controller;

import com.example.activity.common.R;
import com.example.activity.entity.User;
import com.example.activity.service.StudentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class StudentAuthController {

    private final StudentUserService userService;

    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        return userService.login(body.get("username"), body.get("password"));
    }

    @PostMapping("/register")
    public R<User> register(@RequestBody User user) {
        return userService.register(user);
    }
}
