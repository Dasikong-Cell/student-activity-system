package com.example.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.activity.common.R;
import com.example.activity.dto.ActivityQueryDTO;
import com.example.activity.entity.Activity;

public interface StudentActivityService extends IService<Activity> {

    R<Page<Activity>> list(ActivityQueryDTO query);

    R<Activity> create(Activity activity);

    R<Activity> update(Long id, Activity activity);

    R<Void> delete(Long id);

    R<Activity> detail(Long id);

    R<Activity> register(Long activityId, Long userId);

    R<Activity> cancelRegistration(Long activityId, Long userId);

    R<Activity> generateQrToken(Long id);

    R<Activity> offline(Long id);

    R<Activity> publish(Long id);
}
