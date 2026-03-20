package com.yourcompany.restaurant.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Category;
import com.yourcompany.restaurant.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/category")
public class AdminCategoryController {

    @Autowired
    private CategoryService categoryService;

    @PostMapping("/save")
    public Result<?> save(@RequestBody Category category) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null) {
            category.setShopId(staffShopId);
        }
        categoryService.saveOrUpdate(category);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        Long staffShopId = StaffContext.getShopId();
        Category category = categoryService.getById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        if (staffShopId != null && !staffShopId.equals(category.getShopId())) {
            return Result.error("无权限");
        }
        categoryService.removeById(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam Long shopId) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null && !staffShopId.equals(shopId)) {
            return Result.error("无权限");
        }
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", staffShopId == null ? shopId : staffShopId).orderByAsc("sort_order");
        List<Category> list = categoryService.list(queryWrapper);
        return Result.success(list);
    }
}
