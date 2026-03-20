package com.yourcompany.restaurant.controller.mini;

import com.yourcompany.restaurant.common.auth.UserContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mini/order")
public class MiniOrderRemarkController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/updateRemark")
    public Result<?> updateRemark(@RequestBody Order order) {
        if (order.getId() == null) {
            return Result.error("订单ID不能为空");
        }

        Order existingOrder = orderService.getById(order.getId());
        if (existingOrder == null) {
            return Result.error("订单不存在");
        }
        Long userId = UserContext.getUserId();
        if (userId != null && (existingOrder.getUserId() == null || !userId.equals(existingOrder.getUserId()))) {
            return Result.error("无权限");
        }

        existingOrder.setRemark(order.getRemark());
        orderService.updateById(existingOrder);
        return Result.success();
    }

    @PostMapping("/urge")
    public Result<?> urge(@RequestBody Order order) {
        if (order.getId() == null) {
            return Result.error("订单ID不能为空");
        }

        Order existingOrder = orderService.getById(order.getId());
        if (existingOrder == null) {
            return Result.error("订单不存在");
        }
        Long userId = UserContext.getUserId();
        if (userId != null && (existingOrder.getUserId() == null || !userId.equals(existingOrder.getUserId()))) {
            return Result.error("无权限");
        }

        if (existingOrder.getStatus() != 0 && existingOrder.getStatus() != 1) {
            return Result.error("订单状态不支持催单");
        }

        // 这里可以扩展：发送通知给商家、记录催单时间等
        // 目前简单返回成功，实际项目中可以：
        // 1. 记录催单时间到某个字段
        // 2. 发送WebSocket通知给商家端
        // 3. 记录催单次数防止频繁催单

        return Result.success("催单成功，商家会尽快处理");
    }
}
