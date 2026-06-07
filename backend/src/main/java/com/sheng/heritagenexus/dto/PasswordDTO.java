package com.sheng.heritagenexus.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PasswordDTO {

    @NotBlank(message = "用户名不能为空")
    private String userName;

    @NotBlank(message = "旧密码不能为空")
    private String passWord;

    @NotBlank(message = "新密码不能为空")
    private String newPassWord;

    @NotBlank(message = "角色不能为空")
    private String role;
}
