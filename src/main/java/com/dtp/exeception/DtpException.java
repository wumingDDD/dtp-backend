package com.dtp.exeception;

public class DtpException extends RuntimeException {

    private final Integer code;
    public DtpException(ErrorCodeEnum errorCodeEnum){
        super(errorCodeEnum.getMessage());
        this.code=errorCodeEnum.getCode();

    }

    public DtpException(ErrorCodeEnum errorCodeEnum,String message){
        super(message);
        this.code=errorCodeEnum.getCode();

    }


    public DtpException(String message,Integer code) {
        super(message);
        this.code=code;
    }
}
