package com.yourcompany.restaurant.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/statistics")
public class AdminStatisticsController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/today")
    public Result<?> getTodayStatistics(@RequestParam Long shopId) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null && !staffShopId.equals(shopId)) {
            return Result.error("无权限");
        }
        Long finalShopId = staffShopId == null ? shopId : staffShopId;
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().plusDays(1).atStartOfDay();

        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", finalShopId)
                .ge("created_at", todayStart)
                .lt("created_at", todayEnd);

        List<Order> orders = orderService.list(queryWrapper);

        BigDecimal totalAmount = orders.stream()
                .map(order -> order.getTotalAmount() == null ? BigDecimal.ZERO : order.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int orderCount = orders.size();
        int paidCount = (int) orders.stream()
                .filter(order -> Objects.equals(order.getPaymentStatus(), 1))
                .count();

        Map<String, Object> data = new HashMap<>();
        data.put("totalAmount", totalAmount);
        data.put("orderCount", orderCount);
        data.put("paidCount", paidCount);
        data.put("unpaidCount", orderCount - paidCount);

        return Result.success(data);
    }

    @GetMapping("/recent")
    public Result<?> getRecentOrders(@RequestParam Long shopId, @RequestParam(defaultValue = "10") Integer limit) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null && !staffShopId.equals(shopId)) {
            return Result.error("无权限");
        }
        Long finalShopId = staffShopId == null ? shopId : staffShopId;
        int safeLimit = limit == null ? 10 : limit;
        if (safeLimit < 1) {
            safeLimit = 1;
        }
        if (safeLimit > 100) {
            safeLimit = 100;
        }
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", finalShopId)
                .orderByDesc("created_at")
                .last("LIMIT " + safeLimit);

        List<Order> orders = orderService.list(queryWrapper);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<Map<String, Object>> orderList = orders.stream().map(order -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("totalAmount", order.getTotalAmount());
            map.put("status", order.getStatus());
            map.put("createdAt", order.getCreatedAt() == null ? null : order.getCreatedAt().format(formatter));
            return map;
        }).collect(Collectors.toList());

        return Result.success(orderList);
    }
}
