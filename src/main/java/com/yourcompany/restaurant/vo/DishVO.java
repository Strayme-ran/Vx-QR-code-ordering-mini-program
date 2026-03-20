package com.yourcompany.restaurant.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DishVO {
    private Long id;
    private Long shopId;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String image;
    private BigDecimal price;
    private String description;
    private String specs;
    private Integer status;
    private Integer sortOrder;
    private Integer salesCount;
    private Integer stock;
    private LocalDateTime createdAt;
}
