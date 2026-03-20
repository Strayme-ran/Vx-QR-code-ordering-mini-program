package com.yourcompany.restaurant.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.auth.TokenService;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Staff;
import com.yourcompany.restaurant.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/auth")
public class AdminAuthController {

    @Autowired
    private StaffService staffService;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, Object> params) {
        String phone = params.get("phone") == null ? null : String.valueOf(params.get("phone")).trim();
        String name = params.get("name") == null ? null : String.valueOf(params.get("name")).trim();
        Long shopId = params.get("shopId") == null ? null : Long.valueOf(String.valueOf(params.get("shopId")));
        if (phone == null || phone.isEmpty() || name == null || name.isEmpty()) {
            return Result.error("手机号和姓名不能为空");
        }
        QueryWrapper<Staff> q = new QueryWrapper<>();
        q.eq("phone", phone).eq("name", name);
        if (shopId != null) {
            q.eq("shop_id", shopId);
        }
        Staff staff;
        try {
            staff = staffService.getOne(q, false);
        } catch (Exception e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.toLowerCase().contains("doesn't exist") || msg.toLowerCase().contains("does not exist")) {
                return Result.error("staff 表不存在，请初始化数据库");
            }
            return Result.error("登录失败");
        }
        if (staff == null) {
            return Result.error("账号不存在");
        }
        if (staff.getStatus() == null || staff.getStatus() != 1) {
            return Result.error("账号已禁用");
        }
        String token = tokenService.createStaffToken(staff.getId(), staff.getShopId());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("staff", staff);
        return Result.success(data);
    }
}
