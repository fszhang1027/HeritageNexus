package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 系统公告
 * @author 张福生
 * @version 1.0
 * @data 2026/1/11 22:50
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Notice {
    //  主键
    private Integer id;
    //  公告标题
    private String title;
    //  公告内容
    private String content;
    //  发布时间
    private LocalDateTime time;
}
