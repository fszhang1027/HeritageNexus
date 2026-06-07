package com.sheng.heritagenexus.vo;

import lombok.Data;

@Data
public class LoginVO {

    private Integer id;
    private String userName;
    private String name;
    private String avatar;
    private String phone;
    private String email;
    private String role;
    private String token;
}
