package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ActivityDTO {

    private Integer id;

    @NotBlank(message = "活动名称不能为空")
    private String name;

    private String startTime;
    private String endTime;
    private String img;
    private String introduce;
    private String content;
    private Integer num;
    private String status;
}
