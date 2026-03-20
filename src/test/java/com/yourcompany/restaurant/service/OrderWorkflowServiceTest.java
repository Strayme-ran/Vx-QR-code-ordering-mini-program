package com.yourcompany.restaurant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.exception.BusinessException;
import com.yourcompany.restaurant.dto.OrderCompleteConfirmDTO;
import com.yourcompany.restaurant.entity.Dish;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.entity.OrderItem;
import com.yourcompany.restaurant.entity.Table;
import com.yourcompany.restaurant.service.impl.OrderWorkflowService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderWorkflowServiceTest {

    @InjectMocks
    private OrderWorkflowService orderWorkflowService;

    @Mock
    private OrderService orderService;

    @Mock
    private OrderItemService orderItemService;

    @Mock
    private TableService tableService;

    @Mock
    private DishService dishService;

    @Test
    public void completeOrder_shouldUpdateStatusTo3_whenPaidAndStatusValid() {
        Order order = new Order();
        order.setId(10L);
        order.setShopId(1L);
        order.setTableId(2L);
        order.setPaymentStatus(1);
        order.setStatus(2);
        order.setTotalAmount(new BigDecimal("20.00"));

        OrderItem item = new OrderItem();
        item.setOrderId(10L);
        item.setDishId(100L);
        item.setDishPrice(new BigDecimal("10.00"));
        item.setQuantity(2);

        Dish dish = new Dish();
        dish.setId(100L);
        dish.setShopId(1L);

        Table table = new Table();
        table.setId(2L);
        table.setTableNo("A01");

        when(orderService.getById(10L)).thenReturn(order);
        when(orderItemService.list(any(QueryWrapper.class))).thenReturn(Collections.singletonList(item));
        when(dishService.list(any(QueryWrapper.class))).thenReturn(Collections.singletonList(dish));
        when(tableService.getById(2L)).thenReturn(table);
        when(orderService.updateById(any(Order.class))).thenReturn(true);

        OrderCompleteConfirmDTO confirm = new OrderCompleteConfirmDTO();
        confirm.setOrderId(10L);
        confirm.setShopId(1L);
        confirm.setTableNo("A01");
        confirm.setTotalAmount(new BigDecimal("20.00"));

        orderWorkflowService.completeOrder(confirm);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderService).updateById(captor.capture());
        Assertions.assertEquals(10L, captor.getValue().getId());
        Assertions.assertEquals(Integer.valueOf(3), captor.getValue().getStatus());
    }

    @Test
    public void completeOrder_shouldReject_whenUnpaid() {
        Order order = new Order();
        order.setId(10L);
        order.setShopId(1L);
        order.setPaymentStatus(0);
        order.setStatus(2);

        when(orderService.getById(10L)).thenReturn(order);

        OrderCompleteConfirmDTO confirm = new OrderCompleteConfirmDTO();
        confirm.setOrderId(10L);
        confirm.setShopId(1L);

        Assertions.assertThrows(BusinessException.class, () -> orderWorkflowService.completeOrder(confirm));
        verify(orderService).getById(eq(10L));
    }
}

