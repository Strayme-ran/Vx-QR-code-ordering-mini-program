package com.yourcompany.restaurant;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.entity.*;
import com.yourcompany.restaurant.service.*;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@SpringBootApplication
@MapperScan("com.yourcompany.restaurant.mapper")
public class RestaurantApplication implements CommandLineRunner {

    @Autowired
    private ShopService shopService;

    @Autowired
    private TableService tableService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private DishService dishService;

    public static void main(String[] args) {
        SpringApplication.run(RestaurantApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Long shopId = 1L;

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
            System.out.println("=== 店铺数据已初始化 ===");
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
            System.out.println("=== 桌位数据已初始化 ===");
        }

        QueryWrapper<Category> categoryQuery = new QueryWrapper<>();
        categoryQuery.eq("shop_id", shopId);
        if (categoryService.count(categoryQuery) == 0) {
            List<Category> categories = Arrays.asList(
                createCategory(shopId, "热销推荐", 1),
                createCategory(shopId, "主食", 2),
                createCategory(shopId, "小吃", 3),
                createCategory(shopId, "饮品", 4),
                createCategory(shopId, "汤类", 5)
            );
            categoryService.saveBatch(categories);
            System.out.println("=== 分类数据已初始化 ===");
        }

        QueryWrapper<Dish> dishQuery = new QueryWrapper<>();
        dishQuery.eq("shop_id", shopId);
        if (dishService.count(dishQuery) == 0) {
            List<Category> categories = categoryService.list(categoryQuery);
            if (!categories.isEmpty()) {
                List<Dish> dishes = Arrays.asList(
                    createDish(shopId, categories.get(0).getId(), "宫保鸡丁", new BigDecimal("38.00"), "经典川菜，鸡肉鲜嫩，花生酥脆", 1, 100),
                    createDish(shopId, categories.get(0).getId(), "麻婆豆腐", new BigDecimal("22.00"), "麻辣鲜香，口感嫩滑", 2, 80),
                    createDish(shopId, categories.size() > 1 ? categories.get(1).getId() : categories.get(0).getId(), "扬州炒饭", new BigDecimal("28.00"), "粒粒分明，配料丰富", 1, 120),
                    createDish(shopId, categories.size() > 1 ? categories.get(1).getId() : categories.get(0).getId(), "蛋炒饭", new BigDecimal("18.00"), "简单美味，老少皆宜", 2, 90),
                    createDish(shopId, categories.size() > 2 ? categories.get(2).getId() : categories.get(0).getId(), "炸鸡翅", new BigDecimal("16.00"), "外酥里嫩，香气四溢", 1, 150),
                    createDish(shopId, categories.size() > 2 ? categories.get(2).getId() : categories.get(0).getId(), "薯条", new BigDecimal("12.00"), "金黄酥脆，搭配番茄酱", 2, 200),
                    createDish(shopId, categories.size() > 3 ? categories.get(3).getId() : categories.get(0).getId(), "可乐", new BigDecimal("8.00"), "冰镇可乐，清爽解渴", 1, 300),
                    createDish(shopId, categories.size() > 3 ? categories.get(3).getId() : categories.get(0).getId(), "橙汁", new BigDecimal("12.00"), "新鲜榨取，维C满满", 2, 180),
                    createDish(shopId, categories.size() > 4 ? categories.get(4).getId() : categories.get(0).getId(), "紫菜蛋花汤", new BigDecimal("15.00"), "清淡鲜美，营养丰富", 1, 110),
                    createDish(shopId, categories.size() > 4 ? categories.get(4).getId() : categories.get(0).getId(), "西红柿蛋汤", new BigDecimal("12.00"), "家常味道，暖心暖胃", 2, 95)
                );
                dishService.saveBatch(dishes);
                System.out.println("=== 菜品数据已初始化 ===");
            }
        }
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
}