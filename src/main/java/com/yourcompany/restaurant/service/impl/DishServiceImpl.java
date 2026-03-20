package com.yourcompany.restaurant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yourcompany.restaurant.entity.Dish;
import com.yourcompany.restaurant.mapper.DishMapper;
import com.yourcompany.restaurant.service.DishService;
import org.springframework.stereotype.Service;

@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {
}