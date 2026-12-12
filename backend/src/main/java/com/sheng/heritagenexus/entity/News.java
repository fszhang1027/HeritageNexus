package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 资讯信息
 * @author 张福生
 * @version 1.0
 * @data 2026/1/21 12:40
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class News {
    //  主键
    private Integer id;
    //  资讯标题
    private String title;
    //  资讯简介
    private String introduce;
    //  资讯内容
    private String content;
    //  资讯封面
    private String img;
    //  发布时间
    private LocalDateTime time;
    //  浏览量
    private Integer views;
}
