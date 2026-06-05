package com.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.R;
import com.campus.config.JwtUtil;
import com.campus.entity.User;
import com.campus.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public R<?> register(String username, String password, String nickname, String email) {
        if (count(new LambdaQueryWrapper<User>().eq(User::getUsername, username)) > 0) {
            return R.fail("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(StringUtils.hasText(nickname) ? nickname : username);
        user.setEmail(email);
        user.setRole(0);
        user.setStatus(1);
        user.setPostCount(0);
        user.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + username);
        save(user);
        return R.ok();
    }

    public R<?> login(String username, String password) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return R.fail("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            return R.fail(403, "账号已被冻结，请联系管理员");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return R.ok(data);
    }

    public R<?> updateProfile(Long userId, String nickname, String avatar, String email, String phone, String studentId, String college) {
        User user = getById(userId);
        if (user == null) return R.fail("用户不存在");
        if (StringUtils.hasText(nickname)) user.setNickname(nickname);
        if (StringUtils.hasText(avatar)) user.setAvatar(avatar);
        if (StringUtils.hasText(email)) user.setEmail(email);
        if (StringUtils.hasText(phone)) user.setPhone(phone);
        if (StringUtils.hasText(studentId)) user.setStudentId(studentId);
        if (StringUtils.hasText(college)) user.setCollege(college);
        updateById(user);
        return R.ok(user);
    }

    public R<?> changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return R.fail("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
        return R.ok();
    }

    public Page<User> pageUsers(int current, int size, String keyword, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return page(new Page<>(current, size), wrapper);
    }

    public R<?> toggleStatus(Long userId) {
        User user = getById(userId);
        if (user == null) return R.fail("用户不存在");
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        updateById(user);
        return R.ok();
    }
}
