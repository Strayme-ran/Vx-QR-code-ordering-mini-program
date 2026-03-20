package com.yourcompany.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long shopId;
    private Long tableId;
    @TableField(exist = false)
    private String tableNo;
    private Long userId;
    private String orderNo;
    private BigDecimal totalAmount;
    private Integer status;
    private Integer peopleCount;
    private String remark;
    private Integer paymentStatus;
    private LocalDateTime paymentTime;
    private LocalDateTime createdAt;
}