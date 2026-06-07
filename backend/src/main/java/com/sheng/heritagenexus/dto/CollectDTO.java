package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CollectDTO {

    private Integer id;

    @NotNull(message = "活动ID不能为空")
    private Integer activityId;

    private Integer userId;
    private String userName;
    private String time;
    private String activityName;
    private String activityImg;
}
