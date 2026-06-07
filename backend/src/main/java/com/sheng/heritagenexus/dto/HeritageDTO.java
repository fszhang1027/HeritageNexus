package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class HeritageDTO {

    private Integer id;

    @NotBlank(message = "非遗名称不能为空")
    private String name;

    private String img;
    private Integer classifyId;
    private String time;
    private String introduce;
    private String content;
}
