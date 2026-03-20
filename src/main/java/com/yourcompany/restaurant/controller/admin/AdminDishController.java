package com.yourcompany.restaurant.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Category;
import com.yourcompany.restaurant.entity.Dish;
import com.yourcompany.restaurant.service.CategoryService;
import com.yourcompany.restaurant.service.DishService;
import com.yourcompany.restaurant.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/dish")
public class AdminDishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private CategoryService categoryService;

    @PostMapping("/save")
    public Result<?> save(@RequestBody Dish dish) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null) {
            dish.setShopId(staffShopId);
        }
        dishService.saveOrUpdate(dish);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        Long staffShopId = StaffContext.getShopId();
        Dish dish = dishService.getById(id);
        if (dish == null) {
            return Result.error("菜品不存在");
        }
        if (staffShopId != null && !staffShopId.equals(dish.getShopId())) {
            return Result.error("无权限");
        }
        dishService.removeById(id);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") Integer current,
                           @RequestParam(defaultValue = "10") Integer size,
                           @RequestParam Long shopId,
                           @RequestParam(required = false) Long categoryId,
                           @RequestParam(required = false) String name) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null && !staffShopId.equals(shopId)) {
            return Result.error("无权限");
        }
        Long finalShopId = staffShopId == null ? shopId : staffShopId;
        QueryWrapper<Dish> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", finalShopId);
        if (categoryId != null) {
            queryWrapper.eq("category_id", categoryId);
        }
        if (name != null && !name.isEmpty()) {
            queryWrapper.like("name", name);
        }
        queryWrapper.orderByDesc("created_at");
        Page<Dish> dishPage = dishService.page(new Page<>(current, size), queryWrapper);

        // 转换为 VO 并填充分类名称
        Page<DishVO> voPage = new Page<>(dishPage.getCurrent(), dishPage.getSize(), dishPage.getTotal());
        List<Category> categories = categoryService.list(new QueryWrapper<Category>().eq("shop_id", finalShopId));
        Map<Long, String> categoryMap = categories.stream().collect(Collectors.toMap(Category::getId, Category::getName));

        List<DishVO> voList = dishPage.getRecords().stream().map(dish -> {
            DishVO vo = new DishVO();
            BeanUtils.copyProperties(dish, vo);
            vo.setCategoryName(categoryMap.get(dish.getCategoryId()));
            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        return Result.success(voPage);
    }
}
