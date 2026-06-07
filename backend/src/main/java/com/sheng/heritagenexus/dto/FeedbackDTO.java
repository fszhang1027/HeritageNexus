package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class FeedbackDTO {

    private Integer id;

    private String title;

    @NotBlank(message = "反馈内容不能为空")
    private String content;

    private String img;
    private Integer userId;
    private String userName;
    private String time;
    private String answer;
}
