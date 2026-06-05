package com.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.PageResult;
import com.campus.entity.Post;
import com.campus.entity.User;
import com.campus.mapper.PostMapper;
import com.campus.mapper.UserMapper;
import com.campus.model.dto.AiReviewResult;
import com.campus.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PostService extends ServiceImpl<PostMapper, Post> {

    private final UserMapper userMapper;
    private final SensitiveWordService sensitiveWordService;
    private final AiReviewService aiReviewService;

    public PageResult<PostVO> getPostPage(int current, int size, Integer categoryId,
                                          String keyword, Integer status, Long userId,
                                          String orderBy) {
        Page<PostVO> page = new Page<>(current, size);
        baseMapper.selectPostPage(page, categoryId, keyword, status, userId, orderBy);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public Post publishPost(Long userId, Integer categoryId, String title, String content,
                            String coverImage, String images, BigDecimal price,
                            String contact, boolean auditEnabled) {

        // 1. 敏感词规则处理
        title = sensitiveWordService.filter(title);
        content = sensitiveWordService.filter(content);

        // 2. AI辅助审核。AI只提供风险等级和处理建议，不直接决定是否发布。
        AiReviewResult aiResult = aiReviewService.reviewContent(
                title,
                content,
                String.valueOf(categoryId)
        );

        Post post = new Post();
        post.setUserId(userId);
        post.setCategoryId(categoryId);
        post.setTitle(title);
        post.setContent(content);
        post.setCoverImage(coverImage);
        post.setImages(images);
        post.setPrice(price);
        post.setContact(contact);

        // 3. 保存AI审核结果
        post.setAiRiskLevel(aiResult.getRiskLevel());
        post.setAiRiskType(aiResult.getRiskType());
        post.setAiReviewResult(aiResult.getReason());
        post.setAiSuggestion(aiResult.getSuggestion());
        post.setAiReviewTime(LocalDateTime.now());

        // 4. 用户发布内容统一进入待审核，由管理员最终决定是否展示
        post.setStatus(0);

        post.setViewCount(0);
        post.setCommentCount(0);
        post.setIsTop(0);

        save(post);

        userMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .setSql("post_count = post_count + 1"));

        return post;
    }

    public boolean auditPost(Long postId, Integer status, String rejectReason) {
        Post post = getById(postId);
        if (post == null) return false;
        post.setStatus(status);
        post.setRejectReason(rejectReason);
        return updateById(post);
    }

    public void incrementView(Long postId) {
        update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Post>()
                .eq(Post::getId, postId)
                .setSql("view_count = view_count + 1"));
    }

    public PostVO getPostDetail(Long id) {
        return baseMapper.selectPostById(id);
    }

    public long countByStatus(Integer status) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Post::getStatus, status);
        return count(wrapper);
    }
}