package com.campus.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.R;
import com.campus.entity.Carousel;
import com.campus.service.CarouselService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/carousels")
@RequiredArgsConstructor
public class AdminCarouselController {

    private final CarouselService carouselService;

    @GetMapping
    public R<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        Page<Carousel> result = carouselService.pageAll(page, size);
        return R.ok(result.getRecords(), result.getTotal());
    }

    @PostMapping
    public R<Carousel> create(@RequestBody Carousel carousel) {
        carousel.setStatus(1);
        carouselService.save(carousel);
        return R.ok(carousel);
    }

    @PutMapping("/{id}")
    public R<Carousel> update(@PathVariable Integer id, @RequestBody Carousel carousel) {
        carousel.setId(id);
        carouselService.updateById(carousel);
        return R.ok(carousel);
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Integer id) {
        carouselService.removeById(id);
        return R.ok();
    }

    @PutMapping("/{id}/toggle")
    public R<?> toggle(@PathVariable Integer id) {
        Carousel c = carouselService.getById(id);
        if (c == null) return R.fail("轮播图不存在");
        c.setStatus(c.getStatus() == 1 ? 0 : 1);
        carouselService.updateById(c);
        return R.ok();
    }
}
