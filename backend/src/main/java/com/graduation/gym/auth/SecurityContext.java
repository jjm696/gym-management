package com.graduation.gym.auth;

public class SecurityContext {
    private static final ThreadLocal<SecurityUser> HOLDER = new ThreadLocal<SecurityUser>();

    private SecurityContext() {
    }

    public static void set(SecurityUser user) {
        HOLDER.set(user);
    }

    public static SecurityUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
