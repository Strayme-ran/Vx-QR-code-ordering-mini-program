package com.yourcompany.restaurant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.mapper.OrderMapper;
import com.yourcompany.restaurant.service.OrderService;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
}