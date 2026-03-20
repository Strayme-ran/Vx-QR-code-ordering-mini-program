package com.yourcompany.restaurant.dto;

import java.math.BigDecimal;
import java.util.List;

public class OrderCompleteConfirmDTO {
    private Long orderId;
    private Long shopId;
    private String tableNo;
    private BigDecimal totalAmount;
    private List<OrderItemConfirmDTO> items;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getShopId() {
        return shopId;
    }

    public void setShopId(Long shopId) {
        this.shopId = shopId;
    }

    public String getTableNo() {
        return tableNo;
    }

    public void setTableNo(String tableNo) {
        this.tableNo = tableNo;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<OrderItemConfirmDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemConfirmDTO> items) {
        this.items = items;
    }
}
