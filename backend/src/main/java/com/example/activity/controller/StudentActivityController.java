package com.example.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.activity.common.R;
import com.example.activity.dto.ActivityQueryDTO;
import com.example.activity.entity.Activity;
import com.example.activity.service.StudentActivityService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class StudentActivityController {

    private final StudentActivityService activityService;

    @GetMapping
    public R<Page<Activity>> list(ActivityQueryDTO query) {
        return activityService.list(query);
    }

    @GetMapping("/{id}")
    public R<Activity> detail(@PathVariable Long id) {
        return activityService.detail(id);
    }

    @PostMapping
    public R<Activity> create(@RequestBody Activity activity, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId != null) activity.setOrganizerId(Long.valueOf(userId.toString()));
        return activityService.create(activity);
    }

    @PutMapping("/{id}")
    public R<Activity> update(@PathVariable Long id, @RequestBody Activity activity) {
        return activityService.update(id, activity);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        return activityService.delete(id);
    }

    @PostMapping("/{id}/register")
    public R<Activity> register(@PathVariable Long id, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) return R.fail(401, "请先登录");
        return activityService.register(id, Long.valueOf(userId.toString()));
    }

    @PostMapping("/{id}/cancel")
    public R<Activity> cancel(@PathVariable Long id, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) return R.fail(401, "请先登录");
        return activityService.cancelRegistration(id, Long.valueOf(userId.toString()));
    }

    @PostMapping("/{id}/qr")
    public R<Activity> generateQr(@PathVariable Long id) {
        return activityService.generateQrToken(id);
    }

    @PostMapping("/{id}/offline")
    public R<Activity> offline(@PathVariable Long id) {
        return activityService.offline(id);
    }

    @PostMapping("/{id}/publish")
    public R<Activity> publish(@PathVariable Long id) {
        return activityService.publish(id);
    }
}
