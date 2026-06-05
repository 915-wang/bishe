package com.campus.controller;

import com.campus.common.R;
import com.campus.entity.User;
import com.campus.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public R<User> me(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(userService.getById(userId));
    }

    @PutMapping("/profile")
    public R<?> updateProfile(@RequestBody Map<String, String> body, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return userService.updateProfile(userId,
                body.get("nickname"), body.get("avatar"),
                body.get("email"), body.get("phone"),
                body.get("studentId"), body.get("college"));
    }

    @PutMapping("/password")
    public R<?> changePassword(@RequestBody Map<String, String> body, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return userService.changePassword(userId, body.get("oldPassword"), body.get("newPassword"));
    }

    @GetMapping("/{id}")
    public R<User> getUser(@PathVariable Long id) {
        return R.ok(userService.getById(id));
    }
}
