package com.sheng.heritagenexus.vo;

import lombok.Data;

@Data
public class CollectVO {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private String time;
    private String activityName;
    private String activityImg;
    private String userName;
}
