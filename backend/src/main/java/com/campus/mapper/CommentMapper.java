package com.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.entity.Comment;
import com.campus.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    IPage<CommentVO> selectCommentPage(Page<CommentVO> page, @Param("postId") Long postId);
    IPage<CommentVO> selectAllCommentPage(Page<CommentVO> page, @Param("keyword") String keyword);
    IPage<CommentVO> selectMyCommentPage(Page<CommentVO> page, @Param("userId") Long userId);
}
