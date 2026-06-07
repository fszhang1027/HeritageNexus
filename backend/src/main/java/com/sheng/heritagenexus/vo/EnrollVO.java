package com.sheng.heritagenexus.vo;

import lombok.Data;

@Data
public class EnrollVO {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private String time;
    private String status;
    private String reason;
    private String name;
    private String phone;
    private String activityName;
    private String userName;
}
