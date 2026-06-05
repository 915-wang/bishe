package com.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.entity.Carousel;
import com.campus.mapper.CarouselMapper;
import org.springframework.stereotype.Service;

@Service
public class CarouselService extends ServiceImpl<CarouselMapper, Carousel> {

    public Page<Carousel> pageAll(int current, int size) {
        return page(new Page<>(current, size),
                new LambdaQueryWrapper<Carousel>().orderByAsc(Carousel::getSortOrder));
    }
}
