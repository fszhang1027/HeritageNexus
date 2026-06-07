package com.sheng.heritagenexus.vo;

import lombok.Data;

@Data
public class ActivityVO {
    private Integer id;
    private String name;
    private String startTime;
    private String endTime;
    private String img;
    private String introduce;
    private String content;
    private Integer num;
    private String status;
    private boolean userCollect;
}
