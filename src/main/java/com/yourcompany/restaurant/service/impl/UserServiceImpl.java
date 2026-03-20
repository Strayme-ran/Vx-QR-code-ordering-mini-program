package com.yourcompany.restaurant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yourcompany.restaurant.entity.User;
import com.yourcompany.restaurant.mapper.UserMapper;
import com.yourcompany.restaurant.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}