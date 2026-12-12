package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏活动
 * @author 张福生
 * @version 1.0
 * @data 2026/1/29 22:09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Collect {
    //  主键
    private Integer id;
    //  活动 id
    private Integer activityId;
    //  用户 id
    private Integer userId;
    //  时间
    private LocalDateTime time;
    //  活动名称 (关联字段)
    private String activityName;
    //  活动图片 (关联字段)
    private String activityImg;
    //  用户姓名 (关联字段)
    private String userName;
}
