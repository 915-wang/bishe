package com.campus.controller;

import com.campus.common.R;
import com.campus.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public R<?> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String nickname = body.get("nickname");
        String email = body.get("email");
        if (username == null || username.trim().isEmpty()) return R.fail("用户名不能为空");
        if (password == null || password.length() < 6) return R.fail("密码不能少于6位");
        return userService.register(username.trim(), password, nickname, email);
    }

    @PostMapping("/login")
    public R<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) return R.fail("用户名或密码不能为空");
        return userService.login(username.trim(), password);
    }
}
