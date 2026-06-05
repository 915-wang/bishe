package com.campus.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PostVO {
    private Long id;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private String userCollege;
    private Integer categoryId;
    private String categoryName;
    private String categoryColor;
    private String categoryIcon;
    private String title;
    private String content;
    private String coverImage;
    private String images;
    private BigDecimal price;
    private String contact;
    private Integer status;
    private Integer viewCount;
    private Integer commentCount;
    private Integer isTop;
    private String rejectReason;

    /**
     * AI风险等级：0低风险，1中风险，2高风险
     */
    private Integer aiRiskLevel;

    /**
     * AI风险类型
     */
    private String aiRiskType;

    /**
     * AI审核说明
     */
    private String aiReviewResult;

    /**
     * AI处理建议
     */
    private String aiSuggestion;

    /**
     * AI审核时间
     */
    private LocalDateTime aiReviewTime;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}