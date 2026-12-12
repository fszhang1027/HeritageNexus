package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 非遗信息
 * @author 张福生
 * @version 1.0
 * @data 2026/1/18 13:05
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Heritage {
    //  主键
    private Integer id;
    //  名称
    private String name;
    //  图片
    private String img;
    //  分类 ID  (属于哪个非遗分类)
    private Integer classifyId;
    //  时间
    private LocalDateTime time;
    //  描述
    private String introduce;
    //  内容
    private String content;
    //  浏览量
    private Integer views;
    //  分类名称  关联字段
    private String classifyName;
}
