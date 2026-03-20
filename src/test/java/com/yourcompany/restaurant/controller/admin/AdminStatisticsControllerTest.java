package com.yourcompany.restaurant.controller.admin;

import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.service.OrderService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AdminStatisticsControllerTest {

    @InjectMocks
    private AdminStatisticsController controller;

    @Mock
    private OrderService orderService;

    @Test
    public void today_shouldNotThrow_whenNullFieldsExist() {
        Order o1 = new Order();
        o1.setPaymentStatus(null);
        o1.setTotalAmount(null);

        Order o2 = new Order();
        o2.setPaymentStatus(1);

        when(orderService.list(any())).thenReturn(Arrays.asList(o1, o2));

        Result<?> res = (Result<?>) controller.getTodayStatistics(1L);
        Assertions.assertEquals(Integer.valueOf(1), res.getCode());
    }

    @Test
    public void recent_shouldClampLimit_andNotThrow_whenCreatedAtNull() {
        Order o1 = new Order();
        o1.setId(1L);
        o1.setOrderNo("ORD1");
        o1.setCreatedAt(null);

        when(orderService.list(any())).thenReturn(Arrays.asList(o1));

        Result<?> res = (Result<?>) controller.getRecentOrders(1L, -10);
        Assertions.assertEquals(Integer.valueOf(1), res.getCode());
    }
}

