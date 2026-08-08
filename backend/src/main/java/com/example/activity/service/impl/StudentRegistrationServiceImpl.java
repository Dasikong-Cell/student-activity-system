package com.example.activity.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.activity.common.R;
import com.example.activity.dto.RegistrationExcelVO;
import com.example.activity.entity.Activity;
import com.example.activity.entity.Notification;
import com.example.activity.entity.Registration;
import com.example.activity.entity.User;
import com.example.activity.mapper.ActivityMapper;
import com.example.activity.mapper.NotificationMapper;
import com.example.activity.mapper.RegistrationMapper;
import com.example.activity.mapper.UserMapper;
import com.example.activity.service.StudentRegistrationService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentRegistrationServiceImpl extends ServiceImpl<RegistrationMapper, Registration> implements StudentRegistrationService {

    private final UserMapper userMapper;
    private final ActivityMapper activityMapper;
    private final NotificationMapper notificationMapper;

    @Override
    public R<Page<Registration>> list(Integer page, Integer size) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Registration::getCreatedAt);
        return R.ok(page(new Page<>(page, size), wrapper));
    }

    @Override
    public R<Page<Registration>> listByUser(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId).orderByDesc(Registration::getCreatedAt);
        return R.ok(page(new Page<>(page, size), wrapper));
    }

    @Override
    public R<Page<Registration>> listByActivity(Long activityId, Integer page, Integer size) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getActivityId, activityId).orderByDesc(Registration::getCreatedAt);
        return R.ok(page(new Page<>(page, size), wrapper));
    }

    @Override
    public R<Registration> checkin(Long id, Double lat, Double lng, boolean skipLocationCheck) {
        Registration reg = getById(id);
        if (reg == null) return R.fail(404, "报名记录不存在");
        if (!"approved".equals(reg.getStatus())) {
            return R.fail(400, "报名未审核通过，无法签到");
        }
        Activity activity = activityMapper.selectById(reg.getActivityId());
        if (!skipLocationCheck && activity != null && activity.getCheckinLat() != null && activity.getCheckinLng() != null) {
            if (lat == null || lng == null) {
                return R.fail(400, "活动需要位置签到，请开启定位权限");
            }
            double distance = haversine(activity.getCheckinLat(), activity.getCheckinLng(), lat, lng);
            int radius = activity.getCheckinRadius() != null ? activity.getCheckinRadius() : 200;
            if (distance > radius) {
                return R.fail(400, "签到位置超出有效范围（约" + Math.round(distance) + "米，允许" + radius + "米）");
            }
        }
        reg.setStatus("checked_in");
        reg.setCheckinTime(LocalDateTime.now());
        updateById(reg);
        return R.ok(reg);
    }

    private double haversine(double lat1, double lng1, double lat2, double lng2) {
        double R = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * R * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    @Override
    public R<Registration> cancel(Long id, Long userId) {
        Registration reg = getById(id);
        if (reg == null) return R.fail(404, "报名记录不存在");
        if (!reg.getUserId().equals(userId)) return R.fail(403, "无权操作");
        if ("cancelled".equals(reg.getStatus())) return R.fail(400, "已取消");
        reg.setStatus("cancelled");
        updateById(reg);
        return R.ok(reg);
    }

    @Override
    public R<Registration> approve(Long id) {
        Registration reg = getById(id);
        if (reg == null) return R.fail(404, "报名记录不存在");
        if (!"pending".equals(reg.getStatus())) {
            return R.fail(400, "当前状态不可审核");
        }
        reg.setStatus("approved");
        updateById(reg);

        sendNotification(reg.getUserId(), "审核通过",
                "您的报名已通过审核，可以参加活动啦！", "audit_pass");
        return R.ok(reg);
    }

    @Override
    public R<Registration> reject(Long id, String reason) {
        Registration reg = getById(id);
        if (reg == null) return R.fail(404, "报名记录不存在");
        if (!"pending".equals(reg.getStatus())) {
            return R.fail(400, "当前状态不可审核");
        }
        reg.setStatus("rejected");
        reg.setRejectReason(reason);
        updateById(reg);

        String msg = reason != null && !reason.isEmpty()
                ? "您的报名未通过审核，原因：" + reason : "您的报名未通过审核。";
        sendNotification(reg.getUserId(), "审核未通过", msg, "audit_reject");
        return R.ok(reg);
    }

    @Override
    public void exportExcel(Long activityId, HttpServletResponse response) throws Exception {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new IllegalArgumentException("活动不存在");

        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getActivityId, activityId).orderByDesc(Registration::getCreatedAt);
        List<Registration> regs = list(wrapper);

        List<RegistrationExcelVO> rows = new ArrayList<>();
        for (int i = 0; i < regs.size(); i++) {
            Registration r = regs.get(i);
            User u = userMapper.selectById(r.getUserId());
            RegistrationExcelVO vo = new RegistrationExcelVO();
            vo.setIndex(i + 1);
            vo.setStudentNo(u != null ? u.getStudentNo() : "");
            vo.setNickname(u != null ? u.getNickname() : "");
            vo.setDepartment(u != null ? u.getDepartment() : "");
            vo.setMajor(u != null ? u.getMajor() : "");
            vo.setPhone(u != null ? u.getPhone() : "");
            vo.setRegisterTime(r.getCreatedAt() != null ? r.getCreatedAt().toString() : "");
            vo.setAuditStatus(statusLabel(r.getStatus()));
            vo.setCheckinTime(r.getCheckinTime() != null ? r.getCheckinTime().toString() : "");
            rows.add(vo);
        }

        String filename = URLEncoder.encode(activity.getTitle() + "_报名名单.xlsx", StandardCharsets.UTF_8).replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

        EasyExcel.write(response.getOutputStream(), RegistrationExcelVO.class)
                .sheet("报名名单")
                .doWrite(rows);
    }

    private String statusLabel(String status) {
        if (status == null) return "";
        switch (status) {
            case "pending": return "待审核";
            case "approved": return "已通过";
            case "rejected": return "已驳回";
            case "checked_in": return "已签到";
            case "cancelled": return "已取消";
            default: return status;
        }
    }

    private void sendNotification(Long userId, String title, String content, String type) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setTitle(title);
        n.setContent(content);
        n.setType(type);
        n.setIsRead(0);
        notificationMapper.insert(n);
    }
}
