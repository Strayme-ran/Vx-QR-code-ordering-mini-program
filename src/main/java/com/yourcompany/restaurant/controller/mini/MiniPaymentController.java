package com.yourcompany.restaurant.controller.mini;

import com.yourcompany.restaurant.common.auth.TokenInfo;
import com.yourcompany.restaurant.common.auth.TokenService;
import com.yourcompany.restaurant.common.auth.UserContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Order;
import com.yourcompany.restaurant.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/mini/payment")
public class MiniPaymentController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/wechat")
    public Result<?> wechat(@RequestBody Map<String, Object> params) {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        Long userId = UserContext.getUserId();
        if (userId != null && (order.getUserId() == null || !userId.equals(order.getUserId()))) {
            return Result.error("无权限");
        }
        if (order.getPaymentStatus() != null && order.getPaymentStatus() == 1) {
            return Result.error("订单已支付");
        }
        
        Map<String, String> paymentParams = new HashMap<>();
        paymentParams.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        paymentParams.put("nonceStr", "random" + System.currentTimeMillis());
        paymentParams.put("package", "prepay_id=" + System.currentTimeMillis());
        paymentParams.put("signType", "MD5");
        paymentParams.put("paySign", "sign_" + System.currentTimeMillis());

        String payToken = tokenService.createPayToken(order.getId(), userId, order.getTotalAmount() == null ? null : order.getTotalAmount().toString());
        Map<String, Object> data = new HashMap<>();
        data.put("paymentParams", paymentParams);
        data.put("payToken", payToken);
        return Result.success(data);
    }

    @PostMapping("/complete")
    public Result<?> complete(@RequestBody Map<String, Object> params) {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        String payToken = params.get("payToken") == null ? null : String.valueOf(params.get("payToken"));
        
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        Long userId = UserContext.getUserId();
        if (userId != null && (order.getUserId() == null || !userId.equals(order.getUserId()))) {
            return Result.error("无权限");
        }
        if (order.getPaymentStatus() != null && order.getPaymentStatus() == 1) {
            return Result.success(order);
        }

        TokenInfo info = tokenService.parseAndVerify(payToken);
        if (info == null || !"pay".equals(info.getType()) || info.getOrderId() == null || !info.getOrderId().equals(orderId)) {
            return Result.error("支付确认失败");
        }
        if (info.getUserId() == null || !info.getUserId().equals(userId)) {
            return Result.error("支付确认失败");
        }
        String amount = order.getTotalAmount() == null ? null : order.getTotalAmount().toString();
        if (info.getAmount() == null || amount == null || !info.getAmount().equals(amount)) {
            return Result.error("支付确认失败");
        }
        
        order.setPaymentStatus(1);
        order.setPaymentTime(LocalDateTime.now());
        orderService.updateById(order);
        
        return Result.success(order);
    }
}
