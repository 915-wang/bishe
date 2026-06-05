package com.campus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("category")
public class Category {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String icon;
    private String color;
    private String description;
    private Integer sortOrder;
    private Integer status;
    private Integer postCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
