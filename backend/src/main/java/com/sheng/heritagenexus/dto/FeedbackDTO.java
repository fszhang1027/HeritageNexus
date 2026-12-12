package com.sheng.heritagenexus.dto;

import javax.validation.constraints.Size;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class FeedbackDTO {

    private Integer id;

    @NotBlank(message = "反馈标题不能为空")
    @Size(max = 255, message = "反馈标题过长")
    private String title;

    @NotBlank(message = "反馈内容不能为空")
    private String content;

    private String img;
    private Integer userId;
    private String userName;
    private String answer;
}
