package com.dtp.exeception;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCodeEnum {

    PARA_ERROR("参数异常", 400);


    private final String message;
    private final Integer code;

    private ErrorCodeEnum(String message, Integer code) {
        this.message = message;
        this.code = code;
    }
}
