package com.sheng.heritagenexus.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class FeedbackVO {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private String img;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;
    private String answer;
    private String userName;
}
