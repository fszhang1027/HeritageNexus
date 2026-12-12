package com.sheng.heritagenexus.common.auth;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityContext {
    private SecurityContext() {}

    public static LoginUser getCurrentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser user)) {
            throw new AccessDeniedException("请先登录");
        }
        return user;
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(getCurrentUser().getRole());
    }

    public static int userId() {
        return Math.toIntExact(getCurrentUser().getId());
    }

    public static void checkOwner(Integer ownerId) {
        if (!isAdmin() && (ownerId == null || ownerId != userId())) {
            throw new AccessDeniedException("无权操作此记录");
        }
    }
}
