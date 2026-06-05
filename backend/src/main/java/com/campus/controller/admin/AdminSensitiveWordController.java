package com.campus.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.R;
import com.campus.entity.SensitiveWord;
import com.campus.service.SensitiveWordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/sensitive-words")
@RequiredArgsConstructor
public class AdminSensitiveWordController {

    private final SensitiveWordService sensitiveWordService;

    @GetMapping
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<SensitiveWord> result = sensitiveWordService.pageWords(page, size, keyword);
        return R.ok(result.getRecords(), result.getTotal());
    }

    @PostMapping
    public R<SensitiveWord> create(@RequestBody SensitiveWord word) {
        word.setStatus(1);
        sensitiveWordService.save(word);
        return R.ok(word);
    }

    @PutMapping("/{id}")
    public R<SensitiveWord> update(@PathVariable Integer id, @RequestBody SensitiveWord word) {
        word.setId(id);
        sensitiveWordService.updateById(word);
        return R.ok(word);
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Integer id) {
        sensitiveWordService.removeById(id);
        return R.ok();
    }

    @PutMapping("/{id}/toggle")
    public R<?> toggle(@PathVariable Integer id) {
        SensitiveWord w = sensitiveWordService.getById(id);
        if (w == null) return R.fail("敏感词不存在");
        w.setStatus(w.getStatus() == 1 ? 0 : 1);
        sensitiveWordService.updateById(w);
        return R.ok();
    }
}
