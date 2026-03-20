package com.yourcompany.restaurant.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.dto.OrderCompleteConfirmDTO;
import com.yourcompany.restaurant.dto.OrderDetailDTO;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.entity.OrderItem;
import com.yourcompany.restaurant.entity.Table;
import com.yourcompany.restaurant.service.OrderItemService;
import com.yourcompany.restaurant.service.OrderService;
import com.yourcompany.restaurant.service.TableService;
import com.yourcompany.restaurant.service.impl.OrderWorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private TableService tableService;

    @Autowired
    private OrderWorkflowService orderWorkflowService;

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") Integer current,
                           @RequestParam(defaultValue = "10") Integer size,
                           @RequestParam Long shopId,
                           @RequestParam(required = false) Integer status) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null && !staffShopId.equals(shopId)) {
            return Result.error("无权限");
        }
        Long finalShopId = staffShopId == null ? shopId : staffShopId;
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", finalShopId);
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("created_at");
        Page<Order> page = orderService.page(new Page<>(current, size), queryWrapper);
        fillTableNo(page.getRecords());
        return Result.success(page);
    }

    @GetMapping("/detail")
    public Result<?> detail(@RequestParam Long orderId) {
        Order order = orderService.getById(orderId);
        Long staffShopId = StaffContext.getShopId();
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (staffShopId != null && !staffShopId.equals(order.getShopId())) {
            return Result.error("无权限");
        }
        fillTableNo(order);
        QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        List<OrderItem> items = orderItemService.list(queryWrapper);
        return Result.success(new OrderDetailDTO(order, items));
    }

    @PostMapping("/updateStatus")
    public Result<?> updateStatus(@RequestParam Long orderId, @RequestParam Integer status) {
        Order order = orderService.getById(orderId);
        Long staffShopId = StaffContext.getShopId();
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (staffShopId != null && !staffShopId.equals(order.getShopId())) {
            return Result.error("无权限");
        }
        order.setStatus(status);
        orderService.updateById(order);
        return Result.success();
    }

    @PostMapping("/complete")
    public Result<?> complete(@RequestBody OrderCompleteConfirmDTO confirm) {
        Long staffShopId = StaffContext.getShopId();
        if (confirm != null) {
            confirm.setShopId(staffShopId);
        }
        orderWorkflowService.completeOrder(confirm);
        return Result.success();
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

    private void fillTableNo(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return;
        }
        List<Long> tableIds = orders.stream()
                .map(Order::getTableId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (tableIds.isEmpty()) {
            return;
        }
        List<Table> tables = tableService.list(new QueryWrapper<Table>().in("id", tableIds));
        Map<Long, String> tableNoMap = tables.stream().collect(Collectors.toMap(Table::getId, Table::getTableNo, (a, b) -> a));
        for (Order order : orders) {
            if (order.getTableId() != null) {
                order.setTableNo(tableNoMap.get(order.getTableId()));
            }
        }
    }
}
