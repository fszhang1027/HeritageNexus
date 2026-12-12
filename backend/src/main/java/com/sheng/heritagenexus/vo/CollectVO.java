package com.sheng.heritagenexus.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CollectVO {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;
    private String activityName;
    private String activityImg;
    private String userName;
}
