package com.yourcompany.restaurant.common.auth;

public class StaffContext {
    private static final ThreadLocal<Long> STAFF_ID = new ThreadLocal<>();
    private static final ThreadLocal<Long> SHOP_ID = new ThreadLocal<>();

    public static void setStaff(Long staffId, Long shopId) {
        STAFF_ID.set(staffId);
        SHOP_ID.set(shopId);
    }

    public static Long getStaffId() {
        return STAFF_ID.get();
    }

    public static Long getShopId() {
        return SHOP_ID.get();
    }

    public static void clear() {
        STAFF_ID.remove();
        SHOP_ID.remove();
    }
}
