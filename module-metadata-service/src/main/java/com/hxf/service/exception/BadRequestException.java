package com.hxf.service.exception;

public class BadRequestException extends ServiceException {

    public BadRequestException(String message) {
        super(ErrorCodes.INVALID_REQUEST, message);
    }
}
