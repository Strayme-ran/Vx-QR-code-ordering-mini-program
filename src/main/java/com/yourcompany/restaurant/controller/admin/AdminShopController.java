package com.yourcompany.restaurant.controller.admin;

import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Shop;
import com.yourcompany.restaurant.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/shop")
public class AdminShopController {

    @Autowired
    private ShopService shopService;

    @PostMapping("/save")
    public Result<?> save(@RequestBody Shop shop) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null) {
            shop.setId(staffShopId);
        }
        shopService.saveOrUpdate(shop);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<?> info(@RequestParam Long id) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null && !staffShopId.equals(id)) {
            return Result.error("无权限");
        }
        Shop shop = shopService.getById(id);
        return Result.success(shop);
    }
}
