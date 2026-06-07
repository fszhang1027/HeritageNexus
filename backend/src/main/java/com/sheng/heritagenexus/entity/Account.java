package com.sheng.heritagenexus.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用 账户
 * @author 张福生
 * @version 1.0
 * @data 2026/1/4 14:53
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Account {
    //  主键
    private Integer id;
    //  用户账号
    private String userName;
    //  用户密码
    private String passWord;
    //  角色
    private String role;
    //  修改密码 (新密码)
    private String newPassWord;
    //  token
    private String token;
}
