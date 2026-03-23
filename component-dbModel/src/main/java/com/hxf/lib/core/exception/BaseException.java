package com.hxf.lib.core.exception;

/**
 * @author: hexiaofei
 * @date: 2025-02-07 15:47
 */
public class BaseException extends Exception {

    private static final long serialVersionUID = 1L;

    public BaseException() {
        super();
    }

    public BaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public BaseException(String message) {
        super(message);
    }

    public BaseException(Throwable cause) {
        super(cause);
    }
}
