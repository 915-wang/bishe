package com.campus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("post")
public class Post {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer categoryId;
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
     * AI风险类型，如广告引流、辱骂攻击、诈骗风险、隐私泄露等
     */
    private String aiRiskType;

    /**
     * AI审核说明
     */
    private String aiReviewResult;

    /**
     * AI处理建议，如可进入审核、人工复核、建议驳回
     */
    private String aiSuggestion;

    /**
     * AI审核时间
     */
    private LocalDateTime aiReviewTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}