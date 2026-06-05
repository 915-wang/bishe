package com.campus.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.R;
import com.campus.entity.Notification;
import com.campus.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/notifications")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Notification> result = notificationService.pageNotifications(page, size, keyword, status);
        return R.ok(result.getRecords(), result.getTotal());
    }

    @PostMapping
    public R<Notification> create(@RequestBody Notification notification, Authentication auth) {
        Long adminId = (Long) auth.getPrincipal();
        notification.setAdminId(adminId);
        notification.setViewCount(0);
        notificationService.save(notification);
        return R.ok(notification);
    }

    @PutMapping("/{id}")
    public R<Notification> update(@PathVariable Long id, @RequestBody Notification notification) {
        notification.setId(id);
        notificationService.updateById(notification);
        return R.ok(notification);
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        notificationService.removeById(id);
        return R.ok();
    }
}
