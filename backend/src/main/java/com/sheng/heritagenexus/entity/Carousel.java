package com.sheng.heritagenexus.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 轮播图
 * @author 张福生
 * @version 1.0
 * @data 2026/1/21 11:43
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Carousel {
    //  主键
    private Integer id;
    //  非遗 ID
    private Integer heritageId;
    //  图片
    private  String img;
    //  非遗名称 ( 关联非遗表 )
    private String heritageName;
}
