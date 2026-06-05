package com.campus.controller.admin;

import com.campus.common.PageResult;
import com.campus.common.R;
import com.campus.entity.Comment;
import com.campus.entity.Post;
import com.campus.mapper.PostMapper;
import com.campus.service.CommentService;
import com.campus.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;
    private final PostMapper postMapper;

    @GetMapping
    public R<PageResult<CommentVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return R.ok(commentService.adminPageComments(page, size, keyword));
    }

    @PutMapping("/{id}/hide")
    public R<?> hide(@PathVariable Long id) {
        Comment c = commentService.getById(id);
        if (c == null) return R.fail("评论不存在");
        int oldStatus = c.getStatus();
        int newStatus = oldStatus == 1 ? 0 : 1;
        c.setStatus(newStatus);
        commentService.updateById(c);
        // 隐藏时减少评论数，显示时增加评论数
        int delta = newStatus == 0 ? -1 : 1;
        postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
                .eq(Post::getId, c.getPostId())
                .setSql("comment_count = GREATEST(comment_count + " + delta + ", 0)"));
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        Comment c = commentService.getById(id);
        if (c != null && c.getStatus() == 1) {
            postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, c.getPostId())
                    .setSql("comment_count = GREATEST(comment_count - 1, 0)"));
        }
        commentService.removeById(id);
        return R.ok();
    }
}
