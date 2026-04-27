package com.dtp.exeception;

import lombok.Getter;

public class DtpException extends RuntimeException {

    @Getter
    private final Integer code;

    public DtpException(ErrorCodeEnum errorCodeEnum) {
        super(errorCodeEnum.getMessage());
        this.code = errorCodeEnum.getCode();
    }

    public DtpException(ErrorCodeEnum errorCodeEnum, String message) {
        super(message);
        this.code = errorCodeEnum.getCode();
    }

    public DtpException(String message, Integer code) {
        super(message);
        this.code = code;
    }
}
