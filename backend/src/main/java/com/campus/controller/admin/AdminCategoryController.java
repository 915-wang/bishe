package com.campus.controller.admin;

import com.campus.common.R;
import com.campus.entity.Category;
import com.campus.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public R<List<Category>> list() {
        return R.ok(categoryService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSortOrder)));
    }

    @PostMapping
    public R<Category> create(@RequestBody Category category) {
        categoryService.save(category);
        return R.ok(category);
    }

    @PutMapping("/{id}")
    public R<Category> update(@PathVariable Integer id, @RequestBody Category category) {
        category.setId(id);
        categoryService.updateById(category);
        return R.ok(category);
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Integer id) {
        categoryService.removeById(id);
        return R.ok();
    }

    @PutMapping("/{id}/toggle")
    public R<?> toggle(@PathVariable Integer id) {
        Category c = categoryService.getById(id);
        if (c == null) return R.fail("分类不存在");
        c.setStatus(c.getStatus() == 1 ? 0 : 1);
        categoryService.updateById(c);
        return R.ok();
    }
}
