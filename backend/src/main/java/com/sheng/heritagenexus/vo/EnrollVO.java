package com.sheng.heritagenexus.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class EnrollVO {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;
    private String status;
    private String reason;
    private String name;
    private String phone;
    private String activityName;
    private String userName;
}
