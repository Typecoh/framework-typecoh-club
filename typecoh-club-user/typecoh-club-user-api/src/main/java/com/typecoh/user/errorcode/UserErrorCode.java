package com.typecoh.user.errorcode;

import com.typecoh.model.errorcode.ErrorCode;
import lombok.AllArgsConstructor;

/**
 * 用户模块错误码
 *
 * @author Typecoh
 */
@AllArgsConstructor
public enum UserErrorCode implements ErrorCode {

    USER_NOT_EXIST("USER_NOT_EXIST", "用户不存在"),
    USER_EXIST("USER_EXIST", "用户已存在"),
    PHONE_ALREADY_REGISTERED("PHONE_ALREADY_REGISTERED", "手机号已注册"),
    PASSWORD_ERROR("PASSWORD_ERROR", "手机号或密码错误"),
    USER_FROZEN("USER_FROZEN", "账号已被冻结"),
    INVALID_PARAMETER("INVALID_PARAMETER", "参数错误"),
    JWT_KEY_ERROR("JWT_KEY_ERROR", "私钥加载失败"),
    ;

    private final String errorCode;
    private final String errorMsg;

    @Override
    public String getErrorCode() {
        return this.errorCode;
    }

    @Override
    public String getErrorMsg() {
        return this.errorMsg;
    }
}
