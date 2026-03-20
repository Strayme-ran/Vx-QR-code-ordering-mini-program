package com.yourcompany.restaurant.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.auth.UserContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.dto.OrderDetailDTO;
import com.yourcompany.restaurant.entity.Dish;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.entity.OrderItem;
import com.yourcompany.restaurant.entity.Table;
import com.yourcompany.restaurant.service.DishService;
import com.yourcompany.restaurant.service.OrderItemService;
import com.yourcompany.restaurant.service.OrderService;
import com.yourcompany.restaurant.service.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/mini/order")
public class MiniOrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private TableService tableService;

    @Autowired
    private DishService dishService;

    @PostMapping("/create")
    public Result<?> create(@RequestBody Map<String, Object> params) {
        try {
            Long shopId = Long.valueOf(params.get("shopId").toString());
            String tableNo = params.get("tableNo") != null ? params.get("tableNo").toString() : null;
            Long userId = UserContext.getUserId();
            Integer peopleCount = params.get("peopleCount") != null ? Integer.valueOf(params.get("peopleCount").toString()) : 1;
            List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
            if (items == null || items.isEmpty()) {
                return Result.error("订单明细不能为空");
            }
            List<Long> dishIds = items.stream()
                    .map(i -> Long.valueOf(String.valueOf(i.get("dishId"))))
                    .distinct()
                    .collect(Collectors.toList());
            List<Dish> dishes = dishService.list(new QueryWrapper<Dish>().in("id", dishIds));
            if (dishes == null || dishes.size() != dishIds.size()) {
                return Result.error("订单包含不存在的菜品");
            }
            for (Dish dish : dishes) {
                if (dish.getShopId() == null || !dish.getShopId().equals(shopId)) {
                    return Result.error("订单包含非本店菜品");
                }
                if (dish.getStatus() == null || dish.getStatus() != 1) {
                    return Result.error("订单包含已下架菜品");
                }
            }
            Map<Long, Dish> dishMap = dishes.stream().collect(Collectors.toMap(Dish::getId, d -> d));
            BigDecimal totalAmount = BigDecimal.ZERO;
            
            Order order = new Order();
            order.setShopId(shopId);
            order.setTableNo(tableNo);
            order.setUserId(userId);
            order.setPeopleCount(peopleCount);
            order.setStatus(0);
            order.setPaymentStatus(0);
            
            if (tableNo != null && !tableNo.isEmpty()) {
                QueryWrapper<Table> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("shop_id", shopId);
                queryWrapper.eq("table_no", tableNo);
                Table table = tableService.getOne(queryWrapper, false);
                
                if (table == null) {
                    return Result.error("桌位不存在");
                }
                
                order.setTableId(table.getId());
            }
            
            String orderNo = generateOrderNo();
            order.setOrderNo(orderNo);
            
            orderService.save(order);
            
            for (Map<String, Object> item : items) {
                Long dishId = Long.valueOf(String.valueOf(item.get("dishId")));
                Integer quantity = Integer.valueOf(String.valueOf(item.get("quantity")));
                if (quantity == null || quantity <= 0) {
                    return Result.error("订单明细数量不合法");
                }
                Dish dish = dishMap.get(dishId);
                if (dish == null) {
                    return Result.error("订单包含不存在的菜品");
                }
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(order.getId());
                orderItem.setDishId(dishId);
                orderItem.setDishName(dish.getName());
                orderItem.setDishPrice(dish.getPrice());
                orderItem.setQuantity(quantity);
                if (item.get("specs") != null) {
                    orderItem.setSpecs(String.valueOf(item.get("specs")));
                }
                if (item.get("remark") != null) {
                    orderItem.setRemark(String.valueOf(item.get("remark")));
                }
                orderItemService.save(orderItem);
                totalAmount = totalAmount.add(dish.getPrice().multiply(BigDecimal.valueOf(quantity)));
            }
            Order update = new Order();
            update.setId(order.getId());
            update.setTotalAmount(totalAmount);
            orderService.updateById(update);
            order.setTotalAmount(totalAmount);
            
            return Result.success(order);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建订单失败：" + e.getMessage());
        }
    }

    @GetMapping("/detail")
    public Result<?> detail(@RequestParam Long orderId) {
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        Long userId = UserContext.getUserId();
        if (userId != null && (order.getUserId() == null || !userId.equals(order.getUserId()))) {
            return Result.error("无权限");
        }
        if (order != null) {
            fillTableNo(order);
        }
        QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        List<OrderItem> items = orderItemService.list(queryWrapper);
        return Result.success(new OrderDetailDTO(order, items));
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam Long userId) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId != null && userId != null && !currentUserId.equals(userId)) {
            return Result.error("无权限");
        }
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", currentUserId == null ? userId : currentUserId).orderByDesc("created_at");
        List<Order> orders = orderService.list(queryWrapper);
        return Result.success(orders);
    }

    @GetMapping("/listByTable")
    public Result<?> listByTable(@RequestParam Long shopId, @RequestParam String tableNo) {
        Long userId = UserContext.getUserId();
        QueryWrapper<Table> tableQuery = new QueryWrapper<>();
        tableQuery.eq("shop_id", shopId).eq("table_no", tableNo);
        Table table = tableService.getOne(tableQuery, false);
        if (table == null) {
            return Result.success(java.util.Collections.emptyList());
        }

        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", shopId)
            .eq("table_id", table.getId())
            .eq("user_id", userId)
            .orderByDesc("created_at");
        List<Order> orders = orderService.list(queryWrapper);
        if (orders != null && !orders.isEmpty()) {
            for (Order order : orders) {
                order.setTableNo(tableNo);
            }
        }
        return Result.success(orders);
    }

    private void fillTableNo(Order order) {
        if (order == null) {
            return;
        }
        if (order.getTableId() == null) {
            return;
        }

        Table table = tableService.getById(order.getTableId());
        if (table != null) {
            order.setTableNo(table.getTableNo());
        }
    }

    @PostMapping("/cancel")
    public Result<?> cancel(@RequestBody Map<String, Object> params) {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        Long userId = UserContext.getUserId();
        if (userId != null && (order.getUserId() == null || !userId.equals(order.getUserId()))) {
            return Result.error("无权限");
        }
        
        order.setStatus(4);
        orderService.updateById(order);
        
        return Result.success(order);
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestBody Map<String, Object> params) {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        Long userId = UserContext.getUserId();
        if (userId != null && (order.getUserId() == null || !userId.equals(order.getUserId()))) {
            return Result.error("无权限");
        }

        QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.eq("order_id", orderId);
        orderItemService.remove(itemQuery);

        orderService.removeById(orderId);

        return Result.success();
    }

    private String generateOrderNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String dateStr = sdf.format(new Date());
        Random random = new Random();
        int randomNum = random.nextInt(9000) + 1000;
        return "ORD" + dateStr + randomNum;
    }
}
