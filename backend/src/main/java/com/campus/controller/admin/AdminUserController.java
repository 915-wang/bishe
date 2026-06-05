package com.campus.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.R;
import com.campus.entity.User;
import com.campus.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<User> result = userService.pageUsers(page, size, keyword, status);
        return R.ok(result.getRecords(), result.getTotal());
    }

    @PutMapping("/{id}/toggle-status")
    public R<?> toggleStatus(@PathVariable Long id) {
        return userService.toggleStatus(id);
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        userService.removeById(id);
        return R.ok();
    }
}
