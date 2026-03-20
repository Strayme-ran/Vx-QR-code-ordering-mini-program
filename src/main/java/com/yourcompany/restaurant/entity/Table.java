package com.yourcompany.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tables")
public class Table {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long shopId;
    private String tableNo;
    private Integer seatCount;
    private Integer status;
    private LocalDateTime createdAt;
}
