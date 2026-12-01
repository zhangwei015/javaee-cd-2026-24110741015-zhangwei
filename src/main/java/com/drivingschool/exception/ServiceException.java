package com.drivingschool.exception;

/** 业务校验异常：Service 层抛出，由 Servlet 统一捕获并回显到页面 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
