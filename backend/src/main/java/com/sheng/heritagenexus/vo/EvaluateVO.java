package com.sheng.heritagenexus.vo;

import lombok.Data;

@Data
public class EvaluateVO {
    private Integer id;
    private Integer userId;
    private Integer activityId;
    private String content;
    private String time;
    private String activityName;
    private String userName;
    private String userAvatar;
}
