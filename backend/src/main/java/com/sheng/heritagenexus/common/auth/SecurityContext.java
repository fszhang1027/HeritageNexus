package com.sheng.heritagenexus.common.auth;

public class SecurityContext {

    private static final ThreadLocal<LoginUser> CONTEXT = new ThreadLocal<>();

    public static void setCurrentUser(LoginUser user) {
        CONTEXT.set(user);
    }

    public static LoginUser getCurrentUser() {
        return CONTEXT.get();
    }

    public static Long getCurrentUserId() {
        LoginUser user = CONTEXT.get();
        return user != null ? user.getId() : null;
    }

    public static String getCurrentRole() {
        LoginUser user = CONTEXT.get();
        return user != null ? user.getRole() : null;
    }

    public static String getCurrentUsername() {
        LoginUser user = CONTEXT.get();
        return user != null ? user.getUsername() : null;
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
