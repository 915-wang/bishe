package com.campus.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.R;
import com.campus.entity.Notification;
import com.campus.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<Notification> result = notificationService.pageNotifications(page, size, keyword, 1);
        return R.ok(result.getRecords(), result.getTotal());
    }

    @GetMapping("/{id}")
    public R<Notification> detail(@PathVariable Long id) {
        notificationService.incrementView(id);
        return R.ok(notificationService.getById(id));
    }
}
