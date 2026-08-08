package com.example.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.activity.common.R;
import com.example.activity.entity.Notification;
import com.example.activity.service.StudentNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class StudentNotificationController {

    private final StudentNotificationService notificationService;

    @GetMapping
    public R<Page<Notification>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return notificationService.list(page, size);
    }

    @GetMapping("/{id}")
    public R<Notification> detail(@PathVariable Long id) {
        return R.ok(notificationService.getById(id));
    }

    @PostMapping
    public R<Notification> create(@RequestBody Notification notification) {
        return notificationService.create(notification);
    }

    @PutMapping("/{id}")
    public R<Notification> update(@PathVariable Long id, @RequestBody Notification notification) {
        return notificationService.update(id, notification);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        return notificationService.delete(id);
    }
}
