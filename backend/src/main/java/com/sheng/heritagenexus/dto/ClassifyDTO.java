package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ClassifyDTO {

    private Integer id;

    @NotBlank(message = "分类名称不能为空")
    private String name;

    private String img;
    private String introduce;
}
