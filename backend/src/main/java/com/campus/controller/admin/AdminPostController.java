package com.campus.controller.admin;

import com.campus.common.PageResult;
import com.campus.common.R;
import com.campus.service.PostService;
import com.campus.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/posts")
@RequiredArgsConstructor
public class AdminPostController {

    private final PostService postService;

    @GetMapping
    public R<PageResult<PostVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return R.ok(postService.getPostPage(page, size, categoryId, keyword, status, null, "time"));
    }

    @PutMapping("/{id}/audit")
    public R<?> audit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer status = (Integer) body.get("status");
        String rejectReason = (String) body.get("rejectReason");
        postService.auditPost(id, status, rejectReason);
        return R.ok();
    }

    @PutMapping("/{id}/top")
    public R<?> toggleTop(@PathVariable Long id) {
        com.campus.entity.Post post = postService.getById(id);
        if (post == null) return R.fail("帖子不存在");
        post.setIsTop(post.getIsTop() == 1 ? 0 : 1);
        postService.updateById(post);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        postService.removeById(id);
        return R.ok();
    }
}
