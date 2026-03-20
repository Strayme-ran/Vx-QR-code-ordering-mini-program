package com.yourcompany.restaurant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yourcompany.restaurant.entity.Shop;
import com.yourcompany.restaurant.mapper.ShopMapper;
import com.yourcompany.restaurant.service.ShopService;
import org.springframework.stereotype.Service;

@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {
}