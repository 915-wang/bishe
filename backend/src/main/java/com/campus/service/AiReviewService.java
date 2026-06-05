package com.campus.service;

import com.campus.model.dto.AiReviewResult;

public interface AiReviewService {

    AiReviewResult reviewContent(String title, String content, String category);
}