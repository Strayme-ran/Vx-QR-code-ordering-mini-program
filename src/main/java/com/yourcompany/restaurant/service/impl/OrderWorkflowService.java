package com.yourcompany.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.exception.BusinessException;
import com.yourcompany.restaurant.dto.OrderCompleteConfirmDTO;
import com.yourcompany.restaurant.dto.OrderItemConfirmDTO;
import com.yourcompany.restaurant.entity.Dish;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.entity.OrderItem;
import com.yourcompany.restaurant.entity.Table;
import com.yourcompany.restaurant.service.DishService;
import com.yourcompany.restaurant.service.OrderItemService;
import com.yourcompany.restaurant.service.OrderService;
import com.yourcompany.restaurant.service.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class OrderWorkflowService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private TableService tableService;

    @Autowired
    private DishService dishService;

    @Transactional
    public void completeOrder(OrderCompleteConfirmDTO confirm) {
        if (confirm == null || confirm.getOrderId() == null) {
            throw new BusinessException("订单ID不能为空");
        }

        Order order = orderService.getById(confirm.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (confirm.getShopId() != null && !Objects.equals(confirm.getShopId(), order.getShopId())) {
            throw new BusinessException("订单不属于当前店铺");
        }
        if (order.getPaymentStatus() == null || order.getPaymentStatus() != 1) {
            throw new BusinessException("订单未支付，不能完成");
        }
        if (order.getStatus() == null || (order.getStatus() != 1 && order.getStatus() != 2)) {
            throw new BusinessException("订单状态不允许完成");
        }

        List<OrderItem> items = orderItemService.list(new QueryWrapper<OrderItem>().eq("order_id", order.getId()));
        if (items == null || items.isEmpty()) {
            throw new BusinessException("订单明细为空，不能完成");
        }

        validateItemsBasic(items);
        validateDishExists(items, order.getShopId());
        validateTotalAmount(order, items);
        validateTableNo(confirm, order);
        validateClientSnapshot(confirm, items);

        Order update = new Order();
        update.setId(order.getId());
        update.setStatus(3);
        boolean ok = orderService.updateById(update);
        if (!ok) {
            throw new BusinessException("订单完成失败，请重试");
        }
    }

    private void validateItemsBasic(List<OrderItem> items) {
        for (OrderItem item : items) {
            if (item.getDishId() == null) {
                throw new BusinessException("订单明细缺少菜品ID");
            }
            if (item.getDishPrice() == null) {
                throw new BusinessException("订单明细缺少菜品价格");
            }
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new BusinessException("订单明细数量不合法");
            }
        }
    }

    private void validateDishExists(List<OrderItem> items, Long shopId) {
        List<Long> dishIds = items.stream().map(OrderItem::getDishId).distinct().collect(Collectors.toList());
        List<Dish> dishes = dishService.list(new QueryWrapper<Dish>().in("id", dishIds));
        if (dishes == null || dishes.size() != dishIds.size()) {
            throw new BusinessException("订单包含不存在的菜品");
        }
        if (shopId != null) {
            for (Dish dish : dishes) {
                if (!Objects.equals(shopId, dish.getShopId())) {
                    throw new BusinessException("订单包含非本店菜品");
                }
            }
        }
    }

    private void validateTotalAmount(Order order, List<OrderItem> items) {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : items) {
            sum = sum.add(item.getDishPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        BigDecimal expected = normalizeMoney(order.getTotalAmount());
        BigDecimal actual = normalizeMoney(sum);
        if (expected == null || actual == null || expected.compareTo(actual) != 0) {
            throw new BusinessException("订单金额校验失败");
        }
    }

    private void validateTableNo(OrderCompleteConfirmDTO confirm, Order order) {
        if (confirm == null || confirm.getTableNo() == null || confirm.getTableNo().trim().isEmpty()) {
            return;
        }
        if (order.getTableId() == null) {
            throw new BusinessException("订单未绑定桌号");
        }
        Table table = tableService.getById(order.getTableId());
        if (table == null) {
            throw new BusinessException("订单桌号不存在");
        }
        if (!confirm.getTableNo().trim().equals(table.getTableNo())) {
            throw new BusinessException("订单桌号校验失败");
        }
    }

    private void validateClientSnapshot(OrderCompleteConfirmDTO confirm, List<OrderItem> items) {
        if (confirm == null || confirm.getItems() == null || confirm.getItems().isEmpty()) {
            return;
        }
        Map<String, OrderItem> server = new HashMap<>();
        for (OrderItem item : items) {
            server.put(key(item.getDishId(), item.getDishPrice(), item.getSpecs(), item.getRemark()), item);
        }

        for (OrderItemConfirmDTO clientItem : confirm.getItems()) {
            if (clientItem.getDishId() == null || clientItem.getDishPrice() == null || clientItem.getQuantity() == null) {
                throw new BusinessException("订单明细校验参数不完整");
            }
            String k = key(clientItem.getDishId(), clientItem.getDishPrice(), clientItem.getSpecs(), clientItem.getRemark());
            OrderItem matched = server.get(k);
            if (matched == null) {
                throw new BusinessException("订单明细已变更，请刷新后重试");
            }
            if (!Objects.equals(clientItem.getQuantity(), matched.getQuantity())) {
                throw new BusinessException("订单明细数量已变更，请刷新后重试");
            }
        }

        if (confirm.getItems().size() != items.size()) {
            throw new BusinessException("订单明细已变更，请刷新后重试");
        }
        if (confirm.getTotalAmount() != null) {
            BigDecimal expected = normalizeMoney(confirm.getTotalAmount());
            BigDecimal actual = normalizeMoney(items.stream()
                    .map(i -> i.getDishPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            if (expected.compareTo(actual) != 0) {
                throw new BusinessException("订单金额已变更，请刷新后重试");
            }
        }
    }

    private String key(Long dishId, BigDecimal dishPrice, String specs, String remark) {
        return String.valueOf(dishId) + "|" + normalizeMoney(dishPrice) + "|" + safe(specs) + "|" + safe(remark);
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private BigDecimal normalizeMoney(BigDecimal v) {
        if (v == null) {
            return null;
        }
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}

