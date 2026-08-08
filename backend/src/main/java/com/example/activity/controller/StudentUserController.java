package com.example.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.activity.common.R;
import com.example.activity.entity.User;
import com.example.activity.service.StudentUserService;
import com.example.activity.util.PasswordUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class StudentUserController {

    private final StudentUserService userService;

    @GetMapping("/me")
    public R<Map<String, Object>> me(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            return R.fail(401, "请先登录");
        }
        User user = userService.getById(Long.valueOf(userId.toString()));
        if (user == null) {
            return R.fail(404, "用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("avatar", user.getAvatar());
        result.put("role", user.getRole());
        result.put("status", user.getStatus());
        result.put("createdAt", user.getCreatedAt());
        return R.ok(result);
    }

    @PutMapping("/me")
    public R<User> updateMe(@RequestBody User user, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            return R.fail(401, "请先登录");
        }
        Long id = Long.valueOf(userId.toString());
        User exist = userService.getById(id);
        if (exist == null) {
            return R.fail(404, "用户不存在");
        }

        if (user.getNickname() != null) exist.setNickname(user.getNickname());
        if (user.getEmail() != null) exist.setEmail(user.getEmail());
        if (user.getPhone() != null) exist.setPhone(user.getPhone());
        if (user.getAvatar() != null) exist.setAvatar(user.getAvatar());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            exist.setPassword(PasswordUtil.encode(user.getPassword()));
        }

        userService.updateById(exist);
        exist.setPassword(null);
        return R.ok(exist);
    }

    @GetMapping
    public R<Page<User>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword));
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return R.ok(userService.page(new Page<>(page, size), wrapper));
    }

    @GetMapping("/{id}")
    public R<User> detail(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) user.setPassword(null);
        return R.ok(user);
    }

    @PutMapping("/{id}")
    public R<User> update(@PathVariable Long id, @RequestBody User user) {
        User exist = userService.getById(id);
        if (exist == null) {
            return R.fail(404, "用户不存在");
        }
        if (user.getNickname() != null) exist.setNickname(user.getNickname());
        if (user.getEmail() != null) exist.setEmail(user.getEmail());
        if (user.getPhone() != null) exist.setPhone(user.getPhone());
        if (user.getAvatar() != null) exist.setAvatar(user.getAvatar());
        if (user.getRole() != null) exist.setRole(user.getRole());
        if (user.getStatus() != null) exist.setStatus(user.getStatus());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            exist.setPassword(PasswordUtil.encode(user.getPassword()));
        }
        userService.updateById(exist);
        exist.setPassword(null);
        return R.ok(exist);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return R.ok(null);
    }
}
