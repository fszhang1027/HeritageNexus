package com.sheng.heritagenexus.common.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    @Resource
    private JwtProperties jwtProperties;

    public String generateToken(Long userId, String username, String role) {
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withClaim("role", role)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + jwtProperties.getExpiration()))
                .sign(Algorithm.HMAC256(jwtProperties.getSecret()));
    }

    public LoginUser parseToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        try {
            DecodedJWT jwt = JWT.require(Algorithm.HMAC256(jwtProperties.getSecret())).build().verify(token);
            LoginUser user = LoginUser.builder()
                    .id(jwt.getClaim("userId").asLong())
                    .username(jwt.getClaim("username").asString())
                    .role(jwt.getClaim("role").asString())
                    .build();
            SecurityContext.setCurrentUser(user);
            return user;
        } catch (Exception e) {
            log.warn("JWT token 验证失败: {}", e.getMessage());
            return null;
        }
    }

    public Long getUserId(String token) {
        LoginUser user = SecurityContext.getCurrentUser();
        if (user == null) {
            user = parseToken(token);
        }
        return user != null ? user.getId() : null;
    }

    public String getUsername(String token) {
        LoginUser user = SecurityContext.getCurrentUser();
        if (user == null) {
            user = parseToken(token);
        }
        return user != null ? user.getUsername() : null;
    }

    public String getRole(String token) {
        LoginUser user = SecurityContext.getCurrentUser();
        if (user == null) {
            user = parseToken(token);
        }
        return user != null ? user.getRole() : null;
    }

    public boolean isExpired(String token) {
        if (token == null || token.trim().isEmpty()) {
            return true;
        }
        try {
            DecodedJWT jwt = JWT.require(Algorithm.HMAC256(jwtProperties.getSecret())).build().verify(token);
            return jwt.getExpiresAt().before(new Date());
        } catch (TokenExpiredException e) {
            return true;
        } catch (Exception e) {
            return true;
        }
    }
}
