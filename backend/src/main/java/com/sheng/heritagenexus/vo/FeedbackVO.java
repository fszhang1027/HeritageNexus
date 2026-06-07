package com.sheng.heritagenexus.vo;

import lombok.Data;

@Data
public class FeedbackVO {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private String img;
    private String time;
    private String answer;
    private String userName;
}
