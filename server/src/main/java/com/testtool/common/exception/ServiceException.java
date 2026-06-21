package com.testtool.common.exception;

import lombok.Getter;

/**
 * 业务异常，由全局异常处理器统一转为 {@code R.fail}。
 */
@Getter
public class ServiceException extends RuntimeException {

    private final int code;

    public ServiceException(String message) {
        this(500, message);
    }

    public ServiceException(int code, String message) {
        super(message);
        this.code = code;
    }
}
