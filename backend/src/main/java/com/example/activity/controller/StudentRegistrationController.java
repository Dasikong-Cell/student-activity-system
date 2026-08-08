package com.example.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.activity.common.R;
import com.example.activity.entity.Activity;
import com.example.activity.entity.Registration;
import com.example.activity.entity.User;
import com.example.activity.mapper.ActivityMapper;
import com.example.activity.mapper.UserMapper;
import com.example.activity.service.StudentRegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class StudentRegistrationController {

    private final StudentRegistrationService registrationService;
    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;

    @GetMapping
    public R<Page<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean my,
            HttpServletRequest request) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        if (activityId != null) wrapper.eq(Registration::getActivityId, activityId);
        if (status != null && !status.isEmpty()) wrapper.eq(Registration::getStatus, status);
        wrapper.orderByDesc(Registration::getCreatedAt);

        Long currentUserId = null;
        Object userId = request.getAttribute("userId");
        if (userId != null) currentUserId = Long.valueOf(userId.toString());

        if (Boolean.TRUE.equals(my) && currentUserId != null) {
            wrapper.eq(Registration::getUserId, currentUserId);
        }

        Page<Registration> pageParam = new Page<>(page, size);
        Page<Registration> result = registrationService.page(pageParam, wrapper);

        Page<Map<String, Object>> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords( enrich(result.getRecords()) );
        return R.ok(voPage);
    }

    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        Registration reg = registrationService.getById(id);
        if (reg == null) return R.fail(404, "报名记录不存在");
        Map<String, Object> map = new LinkedHashMap<>();
        copyReg(map, reg);
        fillRelations(map, reg);
        return R.ok(map);
    }

    @GetMapping("/my")
    public R<Page<Map<String, Object>>> myRegistrations(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) return R.fail(401, "请先登录");
        return list(page, size, null, null, true, request);
    }

    @GetMapping("/activity/{activityId}")
    public R<Page<Map<String, Object>>> byActivity(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return list(page, size, activityId, null, false, null);
    }

    @PostMapping
    public R<Registration> create(@RequestBody Registration registration, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId != null) registration.setUserId(Long.valueOf(userId.toString()));
        registrationService.save(registration);
        return R.ok(registration);
    }

    @PutMapping("/{id}")
    public R<Registration> update(@PathVariable Long id, @RequestBody Registration registration) {
        registration.setId(id);
        registrationService.updateById(registration);
        return R.ok(registration);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        registrationService.removeById(id);
        return R.ok(null);
    }

    @PostMapping("/{id}/approve")
    public R<Registration> approve(@PathVariable Long id) {
        return registrationService.approve(id);
    }

    @PostMapping("/{id}/reject")
    public R<Registration> reject(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return registrationService.reject(id, reason);
    }

    @PostMapping("/{id}/checkin")
    public R<Registration> checkin(@PathVariable Long id, @RequestBody(required = false) Map<String, Double> body, HttpServletRequest request) {
        Double lat = body != null ? body.get("lat") : null;
        Double lng = body != null ? body.get("lng") : null;
        boolean skip = "admin".equals(request.getAttribute("role"));
        return registrationService.checkin(id, lat, lng, skip);
    }

    @PostMapping("/{id}/cancel")
    public R<Registration> cancel(@PathVariable Long id, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) return R.fail(401, "请先登录");
        return registrationService.cancel(id, Long.valueOf(userId.toString()));
    }

    @GetMapping("/export")
    public void exportExcel(@RequestParam Long activityId, HttpServletResponse response) throws Exception {
        registrationService.exportExcel(activityId, response);
    }

    private List<Map<String, Object>> enrich(List<Registration> regs) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Registration r : regs) {
            Map<String, Object> map = new LinkedHashMap<>();
            copyReg(map, r);
            fillRelations(map, r);
            list.add(map);
        }
        return list;
    }

    private void copyReg(Map<String, Object> map, Registration r) {
        map.put("id", r.getId());
        map.put("activityId", r.getActivityId());
        map.put("userId", r.getUserId());
        map.put("remark", r.getRemark());
        map.put("status", r.getStatus());
        map.put("rejectReason", r.getRejectReason());
        map.put("checkinTime", r.getCheckinTime());
        map.put("createdAt", r.getCreatedAt());
        map.put("updatedAt", r.getUpdatedAt());
    }

    private void fillRelations(Map<String, Object> map, Registration r) {
        Activity act = activityMapper.selectById(r.getActivityId());
        if (act != null) {
            map.put("activityTitle", act.getTitle());
            map.put("activityCategory", act.getCategory());
            map.put("activityLocation", act.getLocation());
            map.put("activityStartTime", act.getStartTime());
            map.put("activityEndTime", act.getEndTime());
        }
        User u = userMapper.selectById(r.getUserId());
        if (u != null) {
            map.put("userNickname", u.getNickname());
            map.put("userUsername", u.getUsername());
            map.put("userStudentNo", u.getStudentNo());
            map.put("userDepartment", u.getDepartment());
            map.put("userMajor", u.getMajor());
        }
    }
}
