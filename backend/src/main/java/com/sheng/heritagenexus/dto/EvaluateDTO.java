package com.sheng.heritagenexus.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.Data;

@Data
public class EvaluateDTO {

    private Integer id;

    @NotBlank(message = "评价内容不能为空")
    @Size(max = 255, message = "评价最多255个字符")
    private String content;
    private Integer userId;
    private Integer activityId;
    private String userName;
    private String activityName;
    private String userAvatar;
}
