package com.sheng.heritagenexus;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/4 16:26
 */

@SpringBootApplication(scanBasePackages = ("com.sheng.heritagenexus"))
@MapperScan("com.sheng.heritagenexus.mapper")
public class HeritageNexusApplication {

    public static void main(String[] args) {
        SpringApplication.run(HeritageNexusApplication.class, args);
    }

}
