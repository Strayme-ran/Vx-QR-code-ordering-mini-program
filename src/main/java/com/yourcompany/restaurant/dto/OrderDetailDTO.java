package com.yourcompany.restaurant.dto;

import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.entity.OrderItem;

import java.util.List;

public class OrderDetailDTO {
    private Order order;
    private List<OrderItem> items;

    public OrderDetailDTO() {
    }

    public OrderDetailDTO(Order order, List<OrderItem> items) {
        this.order = order;
        this.items = items;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}