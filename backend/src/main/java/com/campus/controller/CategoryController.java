package com.campus.controller;

import com.campus.common.R;
import com.campus.entity.Category;
import com.campus.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public R<List<Category>> list() {
        return R.ok(categoryService.listEnabled());
    }

    @GetMapping("/{id}")
    public R<Category> detail(@PathVariable Integer id) {
        return R.ok(categoryService.getById(id));
    }
}
