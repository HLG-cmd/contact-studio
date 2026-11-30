package com.contact.security;

import com.contact.common.BizException;

public class UserContext {
    private static final ThreadLocal<Long> ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void set(Long id, String role) {
        ID.set(id);
        ROLE.set(role);
    }

    public static void clear() {
        ID.remove();
        ROLE.remove();
    }

    public static Long id() {
        return ID.get();
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(ROLE.get());
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new BizException(403, "需要管理员权限");
        }
    }
}
