package com.campus.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long postId;
    private String postTitle;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private Long parentId;
    private Long replyUserId;
    private String replyUserNickname;
    private String content;
    private Integer status;
    private LocalDateTime createdAt;
    private List<CommentVO> children;
}
