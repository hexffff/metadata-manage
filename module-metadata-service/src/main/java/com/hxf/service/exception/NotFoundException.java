package com.hxf.service.exception;

public class NotFoundException extends ServiceException {

    public NotFoundException(int code, String message) {
        super(code, message);
    }
}
