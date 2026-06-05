package com.campus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.common.R;
import com.campus.entity.Post;
import com.campus.entity.User;
import com.campus.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final UserService userService;
    private final PostService postService;
    private final CommentService commentService;
    private final NotificationService notificationService;

    @GetMapping
    public R<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", userService.count());
        data.put("totalPosts", postService.count(new LambdaQueryWrapper<Post>().eq(Post::getStatus, 1)));
        data.put("pendingPosts", postService.count(new LambdaQueryWrapper<Post>().eq(Post::getStatus, 0)));
        data.put("totalComments", commentService.count());
        data.put("totalViews", getTotalViews());
        data.put("todayUsers", userService.count());
        return R.ok(data);
    }

    private long getTotalViews() {
        return postService.list(new LambdaQueryWrapper<Post>().eq(Post::getStatus, 1))
                .stream().mapToLong(p -> p.getViewCount() != null ? p.getViewCount() : 0).sum();
    }
}
