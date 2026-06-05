package com.campus.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.PageResult;
import com.campus.entity.Comment;
import com.campus.entity.Post;
import com.campus.mapper.CommentMapper;
import com.campus.mapper.PostMapper;
import com.campus.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService extends ServiceImpl<CommentMapper, Comment> {

    private final PostMapper postMapper;
    private final SensitiveWordService sensitiveWordService;

    public List<CommentVO> getCommentTree(Long postId) {
        Page<CommentVO> page = new Page<>(1, 500);
        baseMapper.selectCommentPage(page, postId);
        List<CommentVO> all = page.getRecords();

        List<CommentVO> roots = all.stream().filter(c -> c.getParentId() == null).collect(Collectors.toList());
        Map<Long, List<CommentVO>> childMap = all.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(CommentVO::getParentId));

        for (CommentVO root : roots) {
            root.setChildren(childMap.getOrDefault(root.getId(), new ArrayList<>()));
        }
        return roots;
    }

    public Comment addComment(Long postId, Long userId, Long parentId, Long replyUserId, String content) {
        content = sensitiveWordService.filter(content);
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setReplyUserId(replyUserId);
        comment.setContent(content);
        comment.setStatus(1);
        save(comment);

        postMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
                .eq(Post::getId, postId)
                .setSql("comment_count = comment_count + 1"));
        return comment;
    }

    public PageResult<CommentVO> adminPageComments(int current, int size, String keyword) {
        Page<CommentVO> page = new Page<>(current, size);
        baseMapper.selectAllCommentPage(page, keyword);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public PageResult<CommentVO> getMyComments(int current, int size, Long userId) {
        Page<CommentVO> page = new Page<>(current, size);
        baseMapper.selectMyCommentPage(page, userId);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}
