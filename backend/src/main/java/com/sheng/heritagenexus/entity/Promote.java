package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.security.PrivateKey;

/**
 * 宣传视频
 * @author 张福生
 * @version 1.0
 * @data 2026/1/20 18:33
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Promote {

    //  主键
    private Integer id;
    //  图片
    private String img;
    //  视频
    private String video;
    //  标题
    private String title;
    //  时间
    private LocalDateTime time;
    //  浏览量
    private Integer views;

}
