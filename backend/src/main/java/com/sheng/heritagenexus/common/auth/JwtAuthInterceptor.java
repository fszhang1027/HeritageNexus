package com.sheng.heritagenexus.common.auth;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("token");
        if (token == null || token.trim().isEmpty()) {
            return true;
        }
        Long userId = jwtUtil.getUserId(token);
        String role = jwtUtil.getRole(token);
        String username = jwtUtil.getUsername(token);
        if (userId != null && role != null) {
            SecurityContext.setCurrentUser(LoginUser.builder()
                    .id(userId)
                    .role(role)
                    .username(username)
                    .build());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        SecurityContext.clear();
    }
}