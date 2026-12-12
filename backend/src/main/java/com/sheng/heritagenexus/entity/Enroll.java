package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 活动报名
 * @author 张福生
 * @version 1.0
 * @data 2026/1/27 16:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Enroll {
    private Integer id;
    //  主键
    private Integer activityId;
    //  用户 id
    private Integer userId;
    //  报名时间
    private LocalDateTime time;
    //  审核状态
    private String status;
    //  审核原因
    private String reason;
    //  姓名
    private String name;
    //  联系方式
    private String phone;
    //  活动名称 (关联字段)
    private String activityName;
    //  用户名称 (关联字段)
    private String userName;
}
