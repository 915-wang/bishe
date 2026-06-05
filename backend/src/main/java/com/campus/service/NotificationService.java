package com.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.entity.Notification;
import com.campus.mapper.NotificationMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class NotificationService extends ServiceImpl<NotificationMapper, Notification> {

    public Page<Notification> pageNotifications(int current, int size, String keyword, Integer status) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Notification::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(Notification::getStatus, status);
        }
        wrapper.orderByDesc(Notification::getIsTop).orderByDesc(Notification::getCreatedAt);
        return page(new Page<>(current, size), wrapper);
    }

    public void incrementView(Long id) {
        update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Notification>()
                .eq(Notification::getId, id)
                .setSql("view_count = view_count + 1"));
    }
}
