package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员
 * @author 张福生
 * @version 1.0
 * @data 2026//1//20 16:58
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Activity {
    //  主键
    private Integer id;
    //  名称
    private String name;
    //开始时间 
    private LocalDateTime startTime;
    //结束时间 
    private LocalDateTime endTime;
    //图片 
    private String img;
    //简介 
    private String introduce;
    //详情 
    private String content;
    //报名人数 
    private Integer num;
    //状态 
    private String status;
    // 用户是否收藏该活动
    private boolean userCollect;
}
