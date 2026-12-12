package com.sheng.heritagenexus.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class EvaluateVO {
    private Integer id;
    private Integer userId;
    private Integer activityId;
    private String content;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;
    private String activityName;
    private String userName;
    private String userAvatar;
}
