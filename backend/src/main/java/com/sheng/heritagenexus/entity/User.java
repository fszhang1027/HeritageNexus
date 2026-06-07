package com.sheng.heritagenexus.entity;

import lombok.*;

/**
 * 普通用户
 * @author 张福生
 * @version 1.0
 * @data 2026/1/14 16:09
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User extends Account{
    //  昵称
    private String name;
    //  头像
    private String avatar;
    //  手机号码
    private String phone;
    //  电子邮件
    private String email;
}
