package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AdminDTO {

    private Integer id;

    @NotBlank(message = "用户名不能为空")
    private String userName;

    private String passWord;
    private String name;
    private String avatar;
    private String phone;
    private String email;
}
