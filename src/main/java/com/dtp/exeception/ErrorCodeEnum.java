package com.dtp.exeception;

import lombok.Getter;

@Getter
public enum ErrorCodeEnum {

    PARA_ERROR("参数异常", 400),
    POOL_EXIST("线程池已经存在",401);

    private final String message;
    private final Integer code;

    private ErrorCodeEnum(String message, Integer code) {
        this.message = message;
        this.code = code;
    }

}
