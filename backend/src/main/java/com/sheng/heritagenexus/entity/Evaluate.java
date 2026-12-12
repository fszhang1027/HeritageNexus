package com.sheng.heritagenexus.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户评价
 * @author 张福生
 * @version 1.0
 * @data 2026/1/28 16:16
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Evaluate {
    //  主键
    private Integer id;
    //  用户 id
    private Integer userId;
    //  活动 id
    private Integer activityId;
    //  评价内容
    private String content;
    //  时间
    private LocalDateTime time;
    //  活动名称 (关联字段)
    private String activityName;
    //  用户昵称 (关联字段)
    private String userName;
    //  用户所属角色
    private String userAvatar;
}
