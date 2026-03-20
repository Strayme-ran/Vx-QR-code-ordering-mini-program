package com.yourcompany.restaurant.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.auth.UserContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Dish;
import com.yourcompany.restaurant.entity.Favorite;
import com.yourcompany.restaurant.service.DishService;
import com.yourcompany.restaurant.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/mini/favorite")
public class MiniFavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private DishService dishService;

    @PostMapping("/add")
    public Result<?> add(@RequestBody Favorite favorite) {
        Long userId = UserContext.getUserId();
        if (userId == null || favorite.getDishId() == null) {
            return Result.error("参数错误");
        }
        favorite.setUserId(userId);

        QueryWrapper<Favorite> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.eq("dish_id", favorite.getDishId());
        Favorite existing = favoriteService.getOne(query);
        if (existing != null) {
            return Result.error("已收藏");
        }

        favorite.setCreatedAt(LocalDateTime.now());
        favoriteService.save(favorite);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestBody Favorite favorite) {
        Long userId = UserContext.getUserId();
        if (userId == null || favorite.getDishId() == null) {
            return Result.error("参数错误");
        }

        QueryWrapper<Favorite> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.eq("dish_id", favorite.getDishId());
        boolean removed = favoriteService.remove(query);
        if (!removed) {
            return Result.error("收藏不存在");
        }
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Favorite>> list(@RequestParam Long userId) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            return Result.error("参数错误");
        }
        if (userId != null && !currentUserId.equals(userId)) {
            return Result.error("无权限");
        }

        QueryWrapper<Favorite> query = new QueryWrapper<>();
        query.eq("user_id", currentUserId);
        query.orderByDesc("created_at");
        List<Favorite> favorites = favoriteService.list(query);

        if (favorites == null || favorites.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        for (Favorite favorite : favorites) {
            Dish dish = dishService.getById(favorite.getDishId());
            if (dish != null) {
                favorite.setDishName(dish.getName());
                favorite.setDishImage(dish.getImage());
                favorite.setDishDescription(dish.getDescription());
                favorite.setDishPrice(dish.getPrice().toString());
            }
        }

        return Result.success(favorites);
    }
}
