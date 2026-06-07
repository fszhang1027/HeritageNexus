package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PromoteDTO {

    private Integer id;

    @NotBlank(message = "宣传标题不能为空")
    private String title;

    private String img;
    private String video;
    private String time;
}
