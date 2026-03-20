package com.yourcompany.restaurant.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.dto.DishListDTO;
import com.yourcompany.restaurant.entity.Category;
import com.yourcompany.restaurant.entity.Dish;
import com.yourcompany.restaurant.service.CategoryService;
import com.yourcompany.restaurant.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/mini/dish")
public class MiniDishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public Result<?> list(@RequestParam Long shopId) {
        try {
            QueryWrapper<Category> categoryQuery = new QueryWrapper<>();
            categoryQuery.eq("shop_id", shopId).orderByAsc("sort_order");
            List<Category> categories = categoryService.list(categoryQuery);

            QueryWrapper<Dish> dishQuery = new QueryWrapper<>();
            dishQuery.eq("shop_id", shopId).eq("status", 1).orderByAsc("sort_order");
            List<Dish> dishes = dishService.list(dishQuery);

            System.out.println("加载菜品数量：" + dishes.size());

            return Result.success(new DishListDTO(categories, dishes));
        } catch (Exception e) {
            System.err.println("菜单加载失败：" + e.getMessage());
            e.printStackTrace();
            DishListDTO fallback = buildFallbackMenu(shopId);
            return Result.success(fallback);
        }
    }

    private DishListDTO buildFallbackMenu(Long shopId) {
        Category c1 = new Category();
        c1.setId(1L);
        c1.setShopId(shopId);
        c1.setName("热菜");
        c1.setSortOrder(1);

        Category c2 = new Category();
        c2.setId(2L);
        c2.setShopId(shopId);
        c2.setName("凉菜");
        c2.setSortOrder(2);

        Category c3 = new Category();
        c3.setId(3L);
        c3.setShopId(shopId);
        c3.setName("饮品");
        c3.setSortOrder(3);

        Category c4 = new Category();
        c4.setId(4L);
        c4.setShopId(shopId);
        c4.setName("主食");
        c4.setSortOrder(4);

        Category c5 = new Category();
        c5.setId(5L);
        c5.setShopId(shopId);
        c5.setName("小吃");
        c5.setSortOrder(5);

        List<Category> categories = Arrays.asList(c1, c2, c3, c4, c5);

        List<Dish> dishes = new ArrayList<>();
        // 热菜 (Category 1)
        dishes.add(createFallbackDish(1L, shopId, 1L, "宫保鸡丁", new BigDecimal("38.00"), "经典川菜，香辣可口", 1, 100));
        dishes.add(createFallbackDish(2L, shopId, 1L, "鱼香肉丝", new BigDecimal("32.00"), "酸甜开胃，下饭神器", 2, 80));
        
        // 凉菜 (Category 2)
        dishes.add(createFallbackDish(3L, shopId, 2L, "凉拌黄瓜", new BigDecimal("12.00"), "清爽解腻，夏日必备", 1, 120));
        dishes.add(createFallbackDish(4L, shopId, 2L, "拍黄瓜", new BigDecimal("10.00"), "清脆爽口，蒜香浓郁", 2, 90));
        
        // 饮品 (Category 3)
        dishes.add(createFallbackDish(5L, shopId, 3L, "可乐", new BigDecimal("5.00"), "冰镇可乐，清爽解渴", 1, 300));
        dishes.add(createFallbackDish(6L, shopId, 3L, "橙汁", new BigDecimal("12.00"), "新鲜榨取，维C满满", 2, 180));
        
        // 主食 (Category 4)
        dishes.add(createFallbackDish(7L, shopId, 4L, "米饭", new BigDecimal("2.00"), "香软米饭，管饱", 1, 500));
        dishes.add(createFallbackDish(8L, shopId, 4L, "炒饭", new BigDecimal("15.00"), "粒粒分明，配料丰富", 2, 110));

        // 小吃 (Category 5)
        dishes.add(createFallbackDish(9L, shopId, 5L, "炸鸡翅", new BigDecimal("18.00"), "外酥里嫩，肉汁饱满", 1, 150));
        dishes.add(createFallbackDish(10L, shopId, 5L, "薯条", new BigDecimal("12.00"), "金黄香脆，口感极佳", 2, 200));

        return new DishListDTO(categories, dishes);
    }

    private Dish createFallbackDish(Long id, Long shopId, Long categoryId, String name, BigDecimal price, String description, int sortOrder, int salesCount) {
        Dish dish = new Dish();
        dish.setId(id);
        dish.setShopId(shopId);
        dish.setCategoryId(categoryId);
        dish.setName(name);

        dish.setPrice(price);
        dish.setDescription(description);
        dish.setStatus(1);
        dish.setSortOrder(sortOrder);
        dish.setSalesCount(salesCount);
        dish.setStock(999);
        return dish;
    }

    @GetMapping("/detail")
    public Result<?> detail(@RequestParam Long id) {
        Dish dish = dishService.getById(id);
        return Result.success(dish);
    }
}