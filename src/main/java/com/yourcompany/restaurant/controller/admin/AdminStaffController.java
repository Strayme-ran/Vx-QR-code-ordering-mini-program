package com.yourcompany.restaurant.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Staff;
import com.yourcompany.restaurant.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/admin/staff")
public class AdminStaffController {

    @Autowired
    private StaffService staffService;

    @PostMapping("/save")
    public Result<?> save(@RequestBody Staff staff) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null) {
            staff.setShopId(staffShopId);
        }
        if (staff.getCreatedAt() == null) {
            staff.setCreatedAt(LocalDateTime.now());
        }
        staffService.saveOrUpdate(staff);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        Long staffShopId = StaffContext.getShopId();
        Staff staff = staffService.getById(id);
        if (staff == null) {
            return Result.error("员工不存在");
        }
        if (staffShopId != null && !staffShopId.equals(staff.getShopId())) {
            return Result.error("无权限");
        }
        staffService.removeById(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Staff>> list(@RequestParam Long shopId) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null && !staffShopId.equals(shopId)) {
            return Result.error("无权限");
        }
        QueryWrapper<Staff> query = new QueryWrapper<>();
        query.eq("shop_id", staffShopId == null ? shopId : staffShopId).orderByDesc("created_at");
        return Result.success(staffService.list(query));
    }
}
