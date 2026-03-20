package com.yourcompany.restaurant.config;

import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.auth.TokenInfo;
import com.yourcompany.restaurant.common.auth.TokenService;
import com.yourcompany.restaurant.common.auth.UserContext;
import com.yourcompany.restaurant.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private TokenService tokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        if (uri == null) {
            return true;
        }
        String path = stripContextPath(request, uri);
        if (path.startsWith("/mini/")) {
            if (path.equals("/mini/user/login")) {
                return true;
            }
            if (path.startsWith("/mini/shop/") || path.startsWith("/mini/dish/") || path.startsWith("/mini/table/")) {
                return true;
            }
            TokenInfo info = parseFromRequest(request);
            if (info == null || !"user".equals(info.getType()) || info.getUserId() == null) {
                throw new BusinessException(401, "未登录");
            }
            UserContext.setUserId(info.getUserId());
            return true;
        }
        if (path.startsWith("/admin/")) {
            if (path.equals("/admin/auth/login")) {
                return true;
            }
            TokenInfo info = parseFromRequest(request);
            if (info == null || !"staff".equals(info.getType()) || info.getStaffId() == null || info.getShopId() == null) {
                throw new BusinessException(401, "未登录");
            }
            StaffContext.setStaff(info.getStaffId(), info.getShopId());
            return true;
        }
        if (path.startsWith("/upload/")) {
            TokenInfo info = parseFromRequest(request);
            if (info == null || !"staff".equals(info.getType()) || info.getStaffId() == null || info.getShopId() == null) {
                throw new BusinessException(401, "未登录");
            }
            StaffContext.setStaff(info.getStaffId(), info.getShopId());
            return true;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
        StaffContext.clear();
    }

    private TokenInfo parseFromRequest(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        String token = null;
        if (auth != null && auth.startsWith("Bearer ")) {
            token = auth.substring("Bearer ".length()).trim();
        }
        if (token == null || token.isEmpty()) {
            token = request.getHeader("X-Token");
        }
        return tokenService.parseAndVerify(token);
    }

    private String stripContextPath(HttpServletRequest request, String uri) {
        String ctx = request.getContextPath();
        if (ctx == null || ctx.isEmpty()) {
            return uri;
        }
        if (uri.startsWith(ctx)) {
            return uri.substring(ctx.length());
        }
        return uri;
    }
}
