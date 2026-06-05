package com.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.entity.SensitiveWord;
import com.campus.mapper.SensitiveWordMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SensitiveWordService extends ServiceImpl<SensitiveWordMapper, SensitiveWord> {

    public String filter(String text) {
        if (!StringUtils.hasText(text)) {
            return text;
        }

        List<SensitiveWord> words = list(new LambdaQueryWrapper<SensitiveWord>()
                .eq(SensitiveWord::getStatus, 1));

        for (SensitiveWord sw : words) {
            if (sw == null || !StringUtils.hasText(sw.getWord())) {
                continue;
            }

            String replacement = StringUtils.hasText(sw.getReplaceWith())
                    ? sw.getReplaceWith()
                    : repeatStar(sw.getWord().length());

            if (text.contains(sw.getWord())) {
                text = text.replace(sw.getWord(), replacement);
            }
        }

        return text;
    }

    private String repeatStar(int length) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < length; i++) {
            builder.append("*");
        }
        return builder.toString();
    }

    public Page<SensitiveWord> pageWords(int current, int size, String keyword) {
        LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SensitiveWord::getWord, keyword);
        }
        wrapper.orderByDesc(SensitiveWord::getCreatedAt);
        return page(new Page<>(current, size), wrapper);
    }
}