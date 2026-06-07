package com.sheng.heritagenexus.dto;

import lombok.Data;

@Data
public class EvaluateDTO {

    private Integer id;

    private String content;
    private Integer userId;
    private Integer activityId;
    private String time;
    private String userName;
    private String activityName;
    private String userAvatar;
}
