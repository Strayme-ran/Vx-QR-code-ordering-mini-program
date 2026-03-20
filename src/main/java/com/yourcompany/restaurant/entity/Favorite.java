package com.yourcompany.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("favorites")
public class Favorite {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long dishId;
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private String dishName;
    @TableField(exist = false)
    private String dishImage;
    @TableField(exist = false)
    private String dishDescription;
    @TableField(exist = false)
    private String dishPrice;
}
