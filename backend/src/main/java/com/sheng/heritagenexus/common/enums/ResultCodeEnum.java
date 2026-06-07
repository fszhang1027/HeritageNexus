package com.sheng.heritagenexus.common.enums;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 张福生
 * @version 1.0
 * @data 2025/12/30 15:37
 */
@AllArgsConstructor
@NoArgsConstructor
public enum ResultCodeEnum {

    // 成功状态
    SUCCESS(200, "成功"),

    // 请求参数相关错误
    PARAM_ERROR(400, "参数异常"),
    PARAM_LOST_ERROR(4001, "参数缺失"),
    PARAM_PASSWORD_ERROR(5005, "原密码输入错误"),

    // Token相关错误
    TOKEN_INVALID_ERROR(401, "无效的token"),
    TOKEN_CHECK_ERROR(4011, "token验证失败，请重新登录"),

    // 系统异常
    SYSTEM_ERROR(500, "系统异常"),

    // 用户相关错误
    USER_EXIST_ERROR(5001, "用户名已存在"),
    USER_NOT_LOGIN(5002, "用户未登录"),
    USER_ACCOUNT_ERROR(5003, "账号或密码错误"),
    USER_NOT_EXIST_ERROR(5004, "用户不存在");

    private Integer code;
    private String msg;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
