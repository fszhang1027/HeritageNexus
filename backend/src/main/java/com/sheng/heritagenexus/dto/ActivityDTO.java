package com.sheng.heritagenexus.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ActivityDTO {

    private Integer id;

    @NotBlank(message = "活动名称不能为空")
    private String name;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    private String img;
    private String introduce;
    private String content;
    private Integer num;
    private String status;
}
