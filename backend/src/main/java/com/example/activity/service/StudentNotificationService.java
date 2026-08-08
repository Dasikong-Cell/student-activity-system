package com.example.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.activity.common.R;
import com.example.activity.entity.Notification;

public interface StudentNotificationService extends IService<Notification> {

    R<Page<Notification>> list(Integer page, Integer size);

    R<Notification> create(Notification notification);

    R<Notification> update(Long id, Notification notification);

    R<Void> delete(Long id);
}
