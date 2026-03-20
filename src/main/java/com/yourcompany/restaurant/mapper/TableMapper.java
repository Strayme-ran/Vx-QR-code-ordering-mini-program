package com.yourcompany.restaurant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yourcompany.restaurant.entity.Table;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TableMapper extends BaseMapper<Table> {
}
