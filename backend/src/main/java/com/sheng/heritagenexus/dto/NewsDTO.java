package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class NewsDTO {

    private Integer id;

    @NotBlank(message = "资讯标题不能为空")
    private String title;

    private String img;
    private String time;
    private String introduce;
    private String content;
}
