package com.sheng.heritagenexus.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 非遗分类
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:38
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Classify {
    //  主键
    private Integer id;
    //  非遗名称
    private String name;
    //  图片路径
    private String img;
    //  分类描述
    private String introduce;
}
