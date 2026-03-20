package com.yourcompany.restaurant.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.*;
import com.yourcompany.restaurant.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/mini/shop")
public class MiniShopController {

    @Autowired
    private ShopService shopService;

    @Autowired
    private TableService tableService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private DishService dishService;

    @GetMapping("/info")
    public Result<?> info(@RequestParam Long id) {
        Shop shop = shopService.getById(id);
        return Result.success(shop);
    }

    @RequestMapping(value = "/initData", method = {RequestMethod.POST, RequestMethod.GET})
    public Result<?> initData(@RequestParam Long shopId) {
        if (shopId == null) {
            shopId = 1L;
        }

        if (shopService.getById(shopId) == null) {
            Shop shop = new Shop();
            shop.setId(shopId);
            shop.setName("测试餐厅");
            shop.setAddress("测试地址");
            shop.setPhone("13800138000");
            shop.setBusinessHours("09:00-22:00");
            shop.setStatus(1);
            shop.setCreatedAt(LocalDateTime.now());
            shopService.save(shop);
        }

        QueryWrapper<Table> tableQuery = new QueryWrapper<>();
        tableQuery.eq("shop_id", shopId);
        if (tableService.count(tableQuery) == 0) {
            List<Table> tables = Arrays.asList(
                createTable(shopId, "A01", 4),
                createTable(shopId, "A02", 4),
                createTable(shopId, "A03", 6),
                createTable(shopId, "B01", 2),
                createTable(shopId, "B02", 2)
            );
            tableService.saveBatch(tables);
        }

        QueryWrapper<Category> categoryQuery = new QueryWrapper<>();
        categoryQuery.eq("shop_id", shopId);
        List<Category> existingCategories = categoryService.list(categoryQuery);
        Map<Integer, Category> categoryBySortOrder = new HashMap<>();
        for (Category c : existingCategories) {
            if (c.getSortOrder() != null) {
                categoryBySortOrder.put(c.getSortOrder(), c);
            }
        }

        List<Category> desiredCategories = Arrays.asList(
            createCategory(shopId, "热菜", 1),
            createCategory(shopId, "凉菜", 2),
            createCategory(shopId, "饮品", 3),
            createCategory(shopId, "主食", 4),
            createCategory(shopId, "小吃", 5),
            createCategory(shopId, "汤类", 6)
        );

        List<Category> toSave = new ArrayList<>();
        List<Category> toUpdate = new ArrayList<>();
        for (Category desired : desiredCategories) {
            Category existing = categoryBySortOrder.get(desired.getSortOrder());
            if (existing == null) {
                toSave.add(desired);
            } else if (!Objects.equals(existing.getName(), desired.getName())) {
                existing.setName(desired.getName());
                toUpdate.add(existing);
            }
        }
        if (!toSave.isEmpty()) {
            categoryService.saveBatch(toSave);
        }
        if (!toUpdate.isEmpty()) {
            categoryService.updateBatchById(toUpdate);
        }

        QueryWrapper<Dish> dishQuery = new QueryWrapper<>();
        dishQuery.eq("shop_id", shopId);
        List<Category> categories = categoryService.list(categoryQuery.orderByAsc("sort_order"));
        Map<String, Category> categoryByName = new HashMap<>();
        Set<Long> categoryIdSet = new HashSet<>();
        Long hotCategoryId = null;
        for (Category c : categories) {
            categoryByName.put(c.getName(), c);
            categoryIdSet.add(c.getId());
            if (Objects.equals(c.getSortOrder(), 1)) {
                hotCategoryId = c.getId();
            }
        }

        if (hotCategoryId != null) {
            dishService.update(
                new UpdateWrapper<Dish>()
                    .set("category_id", hotCategoryId)
                    .eq("shop_id", shopId)
                    .notIn("category_id", categoryIdSet)
            );
        }

        List<Dish> existingDishes = dishService.list(dishQuery);
        Set<String> dishKeySet = new HashSet<>();
        for (Dish d : existingDishes) {
            dishKeySet.add(d.getCategoryId() + "|" + d.getName());
        }

        List<Dish> seedDishes = new ArrayList<>();
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "热菜", "宫保鸡丁", "38.00", "经典川菜，香辣可口", 1, 100);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "热菜", "鱼香肉丝", "32.00", "酸甜开胃，下饭神器", 2, 80);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "热菜", "麻婆豆腐", "28.00", "麻辣鲜香，嫩滑可口", 3, 60);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "热菜", "回锅肉", "42.00", "肥而不腻，咸香微辣", 4, 40);

        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "凉菜", "凉拌黄瓜", "12.00", "清爽解腻，夏日必备", 1, 200);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "凉菜", "拍黄瓜", "10.00", "清脆爽口，蒜香浓郁", 2, 180);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "凉菜", "凉拌木耳", "14.00", "爽脆可口，营养丰富", 3, 120);

        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "饮品", "可乐", "5.00", "冰镇可乐，清爽解渴", 1, 300);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "饮品", "雪碧", "5.00", "透心凉，心飞扬", 2, 260);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "饮品", "橙汁", "12.00", "鲜榨橙汁，维C满满", 3, 180);

        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "主食", "米饭", "2.00", "香软米饭，管饱", 1, 500);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "主食", "馒头", "1.00", "北方手工馒头", 2, 300);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "主食", "蛋炒饭", "18.00", "简单美味，老少皆宜", 3, 120);

        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "小吃", "炸鸡翅", "18.00", "外酥里嫩，肉汁饱满", 1, 150);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "小吃", "薯条", "12.00", "金黄香脆，老少皆宜", 2, 200);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "小吃", "南瓜饼", "15.00", "香甜软糯，口感极佳", 3, 120);

        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "汤类", "紫菜蛋花汤", "12.00", "鲜香滑嫩，清淡解腻", 1, 110);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "汤类", "西红柿鸡蛋汤", "12.00", "酸甜适口，开胃营养", 2, 95);
        addDishIfMissing(seedDishes, dishKeySet, shopId, categoryByName, "汤类", "养生鸡汤", "28.00", "精选土鸡，温补养生", 3, 70);

        if (!seedDishes.isEmpty()) {
            dishService.saveBatch(seedDishes);
        }

        return Result.success("数据初始化成功");
    }

    private Table createTable(Long shopId, String tableNo, int seatCount) {
        Table table = new Table();
        table.setShopId(shopId);
        table.setTableNo(tableNo);
        table.setSeatCount(seatCount);
        table.setStatus(0);
        table.setCreatedAt(LocalDateTime.now());
        return table;
    }

    private Category createCategory(Long shopId, String name, int sortOrder) {
        Category category = new Category();
        category.setShopId(shopId);
        category.setName(name);
        category.setSortOrder(sortOrder);
        category.setCreatedAt(LocalDateTime.now());
        return category;
    }

    private Dish createDish(Long shopId, Long categoryId, String name, BigDecimal price, String description, int sortOrder, int salesCount) {
        Dish dish = new Dish();
        dish.setShopId(shopId);
        dish.setCategoryId(categoryId);
        dish.setName(name);
        dish.setPrice(price);
        dish.setDescription(description);
        dish.setStatus(1);
        dish.setSortOrder(sortOrder);
        dish.setSalesCount(salesCount);
        dish.setCreatedAt(LocalDateTime.now());
        return dish;
    }

    private void addDishIfMissing(List<Dish> seedDishes,
                                  Set<String> dishKeySet,
                                  Long shopId,
                                  Map<String, Category> categoryByName,
                                  String categoryName,
                                  String dishName,
                                  String price,
                                  String description,
                                  int sortOrder,
                                  int salesCount) {
        Category category = categoryByName.get(categoryName);
        if (category == null) {
            return;
        }
        String key = category.getId() + "|" + dishName;
        if (dishKeySet.contains(key)) {
            return;
        }
        seedDishes.add(createDish(shopId, category.getId(), dishName, new BigDecimal(price), description, sortOrder, salesCount));
        dishKeySet.add(key);
    }
}
