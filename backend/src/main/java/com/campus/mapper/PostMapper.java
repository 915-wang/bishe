package com.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.entity.Post;
import com.campus.vo.PostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostMapper extends BaseMapper<Post> {
    IPage<PostVO> selectPostPage(Page<PostVO> page,
                                 @Param("categoryId") Integer categoryId,
                                 @Param("keyword") String keyword,
                                 @Param("status") Integer status,
                                 @Param("userId") Long userId,
                                 @Param("orderBy") String orderBy);

    PostVO selectPostById(@Param("id") Long id);
}
