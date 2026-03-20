package com.yourcompany.restaurant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yourcompany.restaurant.entity.Table;
import com.yourcompany.restaurant.mapper.TableMapper;
import com.yourcompany.restaurant.service.TableService;
import org.springframework.stereotype.Service;

@Service
public class TableServiceImpl extends ServiceImpl<TableMapper, Table> implements TableService {
}
