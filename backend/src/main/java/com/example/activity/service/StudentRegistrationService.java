package com.example.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.activity.common.R;
import com.example.activity.entity.Registration;

import jakarta.servlet.http.HttpServletResponse;

public interface StudentRegistrationService extends IService<Registration> {

    R<Page<Registration>> list(Integer page, Integer size);

    R<Page<Registration>> listByUser(Long userId, Integer page, Integer size);

    R<Page<Registration>> listByActivity(Long activityId, Integer page, Integer size);

    R<Registration> checkin(Long id, Double lat, Double lng, boolean skipLocationCheck);

    R<Registration> cancel(Long id, Long userId);

    R<Registration> approve(Long id);

    R<Registration> reject(Long id, String reason);

    void exportExcel(Long activityId, HttpServletResponse response) throws Exception;
}
