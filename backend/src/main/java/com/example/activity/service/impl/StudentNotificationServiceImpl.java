package com.example.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.activity.common.R;
import com.example.activity.entity.Notification;
import com.example.activity.mapper.NotificationMapper;
import com.example.activity.service.StudentNotificationService;
import org.springframework.stereotype.Service;

@Service
public class StudentNotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements StudentNotificationService {

    @Override
    public R<Page<Notification>> list(Integer page, Integer size) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Notification::getCreatedAt);
        return R.ok(page(new Page<>(page, size), wrapper));
    }

    @Override
    public R<Notification> create(Notification notification) {
        save(notification);
        return R.ok(notification);
    }

    @Override
    public R<Notification> update(Long id, Notification notification) {
        Notification exist = getById(id);
        if (exist == null) {
            return R.fail(404, "公告不存在");
        }
        notification.setId(id);
        updateById(notification);
        return R.ok(getById(id));
    }

    @Override
    public R<Void> delete(Long id) {
        Notification exist = getById(id);
        if (exist == null) {
            return R.fail(404, "公告不存在");
        }
        removeById(id);
        return R.ok();
    }
}
