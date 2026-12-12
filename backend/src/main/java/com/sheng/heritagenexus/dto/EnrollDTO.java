package com.sheng.heritagenexus.dto;

import javax.validation.constraints.Size;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class EnrollDTO {

    private Integer id;

    @NotNull(message = "活动ID不能为空")
    private Integer activityId;

    private Integer userId;
    private String userName;
    @Size(max = 255, message = "报名信息过长")
    private String phone;
    private String status;
    private String reason;
    @Size(max = 255, message = "报名信息过长")
    private String name;
    private String activityName;
}
