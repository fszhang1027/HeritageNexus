package com.sheng.heritagenexus.common.enums;

/**
 * @author 张福生
 * @version 1.0
 * @data 2025/12/30 15:37
 */
public enum ResultCodeEnum {

    // 成功状态
    SUCCESS(200, "成功"),

    // 请求参数相关错误
    PARAM_PASSWORD_ERROR(5005, "原密码输入错误"),

    // 用户相关错误
    USER_EXIST_ERROR(5001, "用户名已存在"),
    USER_LOGIN_ERROR(5003, "用户名或密码错误"),
    USER_NOT_EXIST_ERROR(5004, "用户不存在");

    private final Integer code;
    private final String msg;

    ResultCodeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
