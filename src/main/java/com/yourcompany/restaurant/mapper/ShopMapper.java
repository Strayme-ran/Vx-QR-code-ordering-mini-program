package com.yourcompany.restaurant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yourcompany.restaurant.entity.Shop;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShopMapper extends BaseMapper<Shop> {
}