package com.sheng.heritagenexus;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/4 16:26
 */

// 登录由业务账户和 JWT 处理，无需自动创建内存用户。
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@MapperScan("com.sheng.heritagenexus.mapper")
public class HeritageNexusApplication {

    public static void main(String[] args) {
        SpringApplication.run(HeritageNexusApplication.class, args);
    }

}
