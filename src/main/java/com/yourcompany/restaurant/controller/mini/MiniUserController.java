package com.yourcompany.restaurant.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.auth.TokenService;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.User;
import com.yourcompany.restaurant.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/mini/user")
public class MiniUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, Object> params) {
        String openid = params.get("openid") != null ? params.get("openid").toString() : null;
        String code = params.get("code") != null ? params.get("code").toString() : null;
        String realOpenid = (openid != null && !openid.isEmpty()) ? openid : code;
        if (realOpenid == null || realOpenid.isEmpty()) {
            return Result.error("缺少 openid/code");
        }

        String nickname = params.get("nickname") != null ? params.get("nickname").toString() : null;
        String avatar = params.get("avatar") != null ? params.get("avatar").toString() : null;

        QueryWrapper<User> q = new QueryWrapper<>();
        q.eq("openid", realOpenid);
        User user = userService.getOne(q, false);

        if (user == null) {
            user = new User();
            user.setOpenid(realOpenid);
            user.setNickname(nickname);
            user.setAvatar(avatar);
            user.setCreatedAt(LocalDateTime.now());
            userService.save(user);
        } else {
            user.setNickname(nickname);
            user.setAvatar(avatar);
            userService.updateById(user);
        }

        String token = tokenService.createUserToken(user.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.success(data);
    }
}
