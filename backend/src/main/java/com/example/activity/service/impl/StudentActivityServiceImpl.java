package com.example.activity.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.activity.common.R;
import com.example.activity.dto.ActivityQueryDTO;
import com.example.activity.entity.Activity;
import com.example.activity.entity.Notification;
import com.example.activity.entity.Registration;
import com.example.activity.mapper.ActivityMapper;
import com.example.activity.mapper.NotificationMapper;
import com.example.activity.mapper.RegistrationMapper;
import com.example.activity.service.StudentActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StudentActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements StudentActivityService {

    private final RegistrationMapper registrationMapper;
    private final NotificationMapper notificationMapper;

    @Override
    public R<Page<Activity>> list(ActivityQueryDTO query) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(Activity::getTitle, query.getKeyword())
                    .or().like(Activity::getDescription, query.getKeyword()));
        }
        if (query.getCategory() != null && !query.getCategory().isEmpty()) {
            wrapper.eq(Activity::getCategory, query.getCategory());
        }
        if (query.getStatus() != null && !query.getStatus().isEmpty()) {
            wrapper.eq(Activity::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(Activity::getCreatedAt);
        return R.ok(page(new Page<>(query.getPage(), query.getSize()), wrapper));
    }

    @Override
    public R<Activity> create(Activity activity) {
        if (activity.getCurrentParticipants() == null) activity.setCurrentParticipants(0);
        if (activity.getStatus() == null) activity.setStatus("upcoming");
        if (activity.getNeedReview() == null) activity.setNeedReview(0);
        save(activity);
        return R.ok(activity);
    }

    @Override
    public R<Activity> update(Long id, Activity activity) {
        Activity exist = getById(id);
        if (exist == null) return R.fail(404, "活动不存在");
        activity.setId(id);
        updateById(activity);
        return R.ok(getById(id));
    }

    @Override
    public R<Void> delete(Long id) {
        Activity exist = getById(id);
        if (exist == null) return R.fail(404, "活动不存在");
        removeById(id);
        return R.ok();
    }

    @Override
    public R<Activity> detail(Long id) {
        Activity activity = getById(id);
        if (activity == null) return R.fail(404, "活动不存在");
        return R.ok(activity);
    }

    @Override
    @Transactional
    public R<Activity> register(Long activityId, Long userId) {
        Activity activity = getById(activityId);
        if (activity == null) return R.fail(404, "活动不存在");

        if ("offline".equals(activity.getStatus()) || "cancelled".equals(activity.getStatus())) {
            return R.fail(400, "活动已下架或取消");
        }

        LocalDateTime now = LocalDateTime.now();
        if (activity.getRegistrationStartTime() != null && now.isBefore(activity.getRegistrationStartTime())) {
            return R.fail(400, "报名尚未开始");
        }
        if (activity.getRegistrationEndTime() != null && now.isAfter(activity.getRegistrationEndTime())) {
            return R.fail(400, "报名已截止");
        }

        long dupCount = registrationMapper.selectCount(
                new LambdaQueryWrapper<Registration>()
                        .eq(Registration::getActivityId, activityId)
                        .eq(Registration::getUserId, userId)
                        .ne(Registration::getStatus, "cancelled")
        );
        if (dupCount > 0) return R.fail(400, "您已报名该活动");

        if (activity.getMaxParticipants() != null
                && activity.getCurrentParticipants() != null
                && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            return R.fail(400, "报名人数已满");
        }

        LambdaUpdateWrapper<Activity> uw = new LambdaUpdateWrapper<>();
        uw.eq(Activity::getId, activityId);
        uw.setSql("current_participants = current_participants + 1");
        uw.setSql("version = version + 1");
        if (activity.getMaxParticipants() != null) {
            uw.lt(Activity::getCurrentParticipants, activity.getMaxParticipants());
        }
        int rows = baseMapper.update(null, uw);
        if (rows == 0) {
            throw new IllegalStateException("报名人数已满，请稍后再试");
        }

        Registration reg = new Registration();
        reg.setActivityId(activityId);
        reg.setUserId(userId);
        if (activity.getNeedReview() != null && activity.getNeedReview() == 1) {
            reg.setStatus("pending");
        } else {
            reg.setStatus("approved");
        }
        registrationMapper.insert(reg);

        Activity fresh = getById(activityId);
        if (fresh != null && fresh.getMaxParticipants() != null
                && fresh.getCurrentParticipants() >= fresh.getMaxParticipants()
                && !"full".equals(fresh.getStatus())) {
            LambdaUpdateWrapper<Activity> statusUw = new LambdaUpdateWrapper<>();
            statusUw.eq(Activity::getId, activityId);
            statusUw.set(Activity::getStatus, "full");
            baseMapper.update(null, statusUw);
        }

        Notification notice = new Notification();
        notice.setUserId(userId);
        notice.setTitle("报名成功");
        String need = activity.getNeedReview() != null && activity.getNeedReview() == 1 ? "，等待管理员审核" : "";
        notice.setContent("您成功报名活动「" + activity.getTitle() + "」" + need + "。");
        notice.setType("registration");
        notice.setIsRead(0);
        notificationMapper.insert(notice);

        return R.ok(fresh);
    }

    @Override
    @Transactional
    public R<Activity> cancelRegistration(Long activityId, Long userId) {
        Registration reg = registrationMapper.selectOne(
                new LambdaQueryWrapper<Registration>()
                        .eq(Registration::getActivityId, activityId)
                        .eq(Registration::getUserId, userId)
                        .ne(Registration::getStatus, "cancelled")
        );
        if (reg == null) return R.fail(400, "未找到报名记录");
        reg.setStatus("cancelled");
        registrationMapper.updateById(reg);

        Activity activity = getById(activityId);
        if (activity != null && activity.getCurrentParticipants() != null && activity.getCurrentParticipants() > 0) {
            int next = activity.getCurrentParticipants() - 1;
            activity.setCurrentParticipants(next);
            if ("full".equals(activity.getStatus())) {
                activity.setStatus("upcoming");
            }
            updateById(activity);
        }
        return R.ok(activity);
    }

    @Override
    public R<Activity> generateQrToken(Long id) {
        Activity activity = getById(id);
        if (activity == null) return R.fail(404, "活动不存在");
        activity.setQrToken(IdUtil.simpleUUID());
        updateById(activity);
        return R.ok(activity);
    }

    @Override
    public R<Activity> offline(Long id) {
        Activity activity = getById(id);
        if (activity == null) return R.fail(404, "活动不存在");
        activity.setStatus("offline");
        updateById(activity);
        return R.ok(activity);
    }

    @Override
    public R<Activity> publish(Long id) {
        Activity activity = getById(id);
        if (activity == null) return R.fail(404, "活动不存在");
        activity.setStatus("upcoming");
        updateById(activity);
        return R.ok(activity);
    }
}
