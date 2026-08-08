package com.example.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.activity.common.R;
import com.example.activity.entity.User;
import com.example.activity.mapper.UserMapper;
import com.example.activity.service.StudentUserService;
import com.example.activity.util.JwtUtil;
import com.example.activity.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentUserServiceImpl extends ServiceImpl<UserMapper, User> implements StudentUserService {

    private final JwtUtil jwtUtil;

    @Override
    public R<Map<String, Object>> login(String username, String password) {
        User user = lambdaQuery()
                .eq(User::getUsername, username)
                .or()
                .eq(User::getStudentNo, username)
                .one();
        if (user == null) {
            return R.fail(401, "用户不存在");
        }
        if (!PasswordUtil.check(password, user.getPassword())) {
            return R.fail(401, "密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return R.fail(403, "账号已禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("studentNo", user.getStudentNo());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());
        userInfo.put("department", user.getDepartment());
        userInfo.put("major", user.getMajor());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("role", user.getRole());
        result.put("user", userInfo);

        return R.ok(result);
    }

    @Override
    public R<User> register(User user) {
        User exist = lambdaQuery().eq(User::getUsername, user.getUsername()).one();
        if (exist != null) return R.fail("用户名已存在");
        if (user.getStudentNo() != null && !user.getStudentNo().isEmpty()) {
            User dup = lambdaQuery().eq(User::getStudentNo, user.getStudentNo()).one();
            if (dup != null) return R.fail("学号已被注册");
        }
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setRole("student");
        user.setStatus(1);
        save(user);

        User safeUser = new User();
        safeUser.setId(user.getId());
        safeUser.setUsername(user.getUsername());
        safeUser.setStudentNo(user.getStudentNo());
        safeUser.setNickname(user.getNickname());
        safeUser.setEmail(user.getEmail());
        safeUser.setPhone(user.getPhone());
        safeUser.setDepartment(user.getDepartment());
        safeUser.setMajor(user.getMajor());
        safeUser.setRole(user.getRole());
        safeUser.setStatus(user.getStatus());
        return R.ok(safeUser);
    }
}
