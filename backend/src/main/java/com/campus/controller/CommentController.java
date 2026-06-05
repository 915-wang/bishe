package com.campus.controller;

import com.campus.common.PageResult;
import com.campus.common.R;
import com.campus.entity.Comment;
import com.campus.entity.Post;
import com.campus.mapper.PostMapper;
import com.campus.service.CommentService;
import com.campus.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final PostMapper postMapper;

    @GetMapping("/post/{postId}")
    public R<List<CommentVO>> getComments(@PathVariable Long postId) {
        return R.ok(commentService.getCommentTree(postId));
    }

    @GetMapping("/my")
    public R<PageResult<CommentVO>> myComments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(commentService.getMyComments(page, size, userId));
    }

    @PostMapping
    public R<Comment> addComment(@RequestBody Map<String, Object> body, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Long postId = Long.valueOf(body.get("postId").toString());
        Long parentId = body.get("parentId") != null ? Long.valueOf(body.get("parentId").toString()) : null;
        Long replyUserId = body.get("replyUserId") != null ? Long.valueOf(body.get("replyUserId").toString()) : null;
        String content = (String) body.get("content");
        if (content == null || content.trim().isEmpty()) return R.fail("评论内容不能为空");
        return R.ok(commentService.addComment(postId, userId, parentId, replyUserId, content));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Comment c = commentService.getById(id);
        if (c == null || !c.getUserId().equals(userId)) return R.fail("无权操作");
        commentService.removeById(id);
        postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
                .eq(Post::getId, c.getPostId())
                .setSql("comment_count = GREATEST(comment_count - 1, 0)"));
        return R.ok();
    }
}
