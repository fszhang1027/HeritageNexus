package com.sheng.heritagenexus.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.common.auth.JwtAuthenticationFilter;
import com.sheng.heritagenexus.common.auth.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtUtil jwt, ObjectMapper json,
                                            UrlBasedCorsConfigurationSource corsConfigurationSource) throws Exception {
        // 认证只读取显式提交的 token 头，不使用 Cookie 或 Session。
        http.cors(cors -> cors.configurationSource(corsConfigurationSource))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .requestCache(cache -> cache.disable())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .logout(logout -> logout.disable())
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((req, res, e) -> error(json, res, 401, "请重新登录"))
                .accessDeniedHandler((req, res, e) -> error(json, res, 403, "无权执行此操作")))
            .authorizeRequests(rules -> rules
                .antMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()
                .antMatchers(HttpMethod.GET, "/files/download/*").permitAll()
                .antMatchers(HttpMethod.GET, "/activity/**", "/heritage/**", "/carousel/**", "/classify/**",
                    "/news/**", "/notice/**", "/promote/**", "/evaluate/selectPage",
                    "/enroll/selectPage", "/collect/selectPage", "/feedback/selectPage").authenticated()
                .antMatchers(HttpMethod.POST, "/files/upload", "/aiChat", "/aiChat/stream", "/enroll/add", "/collect/add",
                    "/feedback/add", "/evaluate/add").authenticated()
                .antMatchers(HttpMethod.PUT, "/auth/updatePassWord", "/user/update", "/enroll/cancel/*",
                    "/evaluate/update").authenticated()
                .antMatchers(HttpMethod.DELETE, "/collect/delete/batch", "/feedback/delete/batch",
                    "/evaluate/delete/batch").hasRole("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/collect/delete/*", "/feedback/delete/*",
                    "/evaluate/delete/*").authenticated()
                .anyRequest().hasRole("ADMIN"))
            .addFilterBefore(new JwtAuthenticationFilter(jwt), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private void error(ObjectMapper json, HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        json.writeValue(response.getOutputStream(), Result.error(status, message));
    }
}
