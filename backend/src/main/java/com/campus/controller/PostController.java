package com.campus.controller;

import com.campus.common.PageResult;
import com.campus.common.R;
import com.campus.entity.Post;
import com.campus.service.PostService;
import com.campus.service.SystemConfigService;
import com.campus.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final SystemConfigService systemConfigService;

    @GetMapping
    public R<PageResult<PostVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "time") String orderBy) {
        return R.ok(postService.getPostPage(page, size, categoryId, keyword, 1, null, orderBy));
    }

    @GetMapping("/{id}")
    public R<PostVO> detail(@PathVariable Long id) {
        postService.incrementView(id);
        PostVO post = postService.getPostDetail(id);
        return R.ok(post);
    }

    @PostMapping
    public R<Post> publish(@RequestBody Map<String, Object> body, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Integer categoryId = (Integer) body.get("categoryId");
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        String coverImage = (String) body.get("coverImage");
        String images = body.get("images") != null ? body.get("images").toString() : null;
        BigDecimal price = body.get("price") != null ? new BigDecimal(body.get("price").toString()) : null;
        String contact = (String) body.get("contact");
        boolean auditEnabled = "true".equals(systemConfigService.getValue("post_audit_enabled", "true"));
        Post post = postService.publishPost(userId, categoryId, title, content, coverImage, images, price, contact, auditEnabled);
        return R.ok(post);
    }

    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Post post = postService.getById(id);
        if (post == null || !post.getUserId().equals(userId)) return R.fail("无权操作");
        if (body.get("title") != null) post.setTitle((String) body.get("title"));
        if (body.get("content") != null) post.setContent((String) body.get("content"));
        if (body.get("coverImage") != null) post.setCoverImage((String) body.get("coverImage"));
        if (body.get("contact") != null) post.setContact((String) body.get("contact"));
        postService.updateById(post);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Post post = postService.getById(id);
        if (post == null || !post.getUserId().equals(userId)) return R.fail("无权操作");
        postService.removeById(id);
        return R.ok();
    }

    @GetMapping("/my")
    public R<PageResult<PostVO>> myPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(postService.getPostPage(page, size, null, null, null, userId, "time"));
    }
}
