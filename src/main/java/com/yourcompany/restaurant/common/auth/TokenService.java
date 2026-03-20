package com.yourcompany.restaurant.common.auth;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Component
public class TokenService {

    @Value("${auth.secret:demo-secret}")
    private String secret;

    @Value("${auth.userExpireSeconds:2592000}")
    private Long userExpireSeconds;

    @Value("${auth.staffExpireSeconds:2592000}")
    private Long staffExpireSeconds;

    public String createUserToken(Long userId) {
        long exp = System.currentTimeMillis() + userExpireSeconds * 1000;
        Map<String, Object> payload = new HashMap<>();
        payload.put("typ", "user");
        payload.put("uid", userId);
        payload.put("exp", exp);
        return JWTUtil.createToken(payload, secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createStaffToken(Long staffId, Long shopId) {
        long exp = System.currentTimeMillis() + staffExpireSeconds * 1000;
        Map<String, Object> payload = new HashMap<>();
        payload.put("typ", "staff");
        payload.put("sid", staffId);
        payload.put("shopId", shopId);
        payload.put("exp", exp);
        return JWTUtil.createToken(payload, secret.getBytes(StandardCharsets.UTF_8));
    }

    public TokenInfo parseAndVerify(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        boolean ok = JWTUtil.verify(token, secret.getBytes(StandardCharsets.UTF_8));
        if (!ok) {
            return null;
        }
        JWT jwt = JWTUtil.parseToken(token);
        Object typ = jwt.getPayload("typ");
        Object exp = jwt.getPayload("exp");
        if (exp == null) {
            return null;
        }
        long expMs = Long.parseLong(String.valueOf(exp));
        if (System.currentTimeMillis() > expMs) {
            return null;
        }
        TokenInfo info = new TokenInfo();
        info.setType(typ == null ? null : String.valueOf(typ));
        Object uid = jwt.getPayload("uid");
        Object sid = jwt.getPayload("sid");
        Object shopId = jwt.getPayload("shopId");
        Object oid = jwt.getPayload("oid");
        Object amt = jwt.getPayload("amt");
        if (uid != null) {
            info.setUserId(Long.valueOf(String.valueOf(uid)));
        }
        if (sid != null) {
            info.setStaffId(Long.valueOf(String.valueOf(sid)));
        }
        if (shopId != null) {
            info.setShopId(Long.valueOf(String.valueOf(shopId)));
        }
        if (oid != null) {
            info.setOrderId(Long.valueOf(String.valueOf(oid)));
        }
        if (amt != null) {
            info.setAmount(String.valueOf(amt));
        }
        return info;
    }

    public String createPayToken(Long orderId, Long userId, String amount) {
        long exp = System.currentTimeMillis() + 15 * 60 * 1000;
        Map<String, Object> payload = new HashMap<>();
        payload.put("typ", "pay");
        payload.put("oid", orderId);
        payload.put("uid", userId);
        payload.put("amt", amount);
        payload.put("exp", exp);
        return JWTUtil.createToken(payload, secret.getBytes(StandardCharsets.UTF_8));
    }
}
