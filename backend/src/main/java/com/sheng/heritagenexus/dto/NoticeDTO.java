package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class NoticeDTO {

    private Integer id;

    @NotBlank(message = "公告标题不能为空")
    private String title;

    private String time;
    private String content;
}
