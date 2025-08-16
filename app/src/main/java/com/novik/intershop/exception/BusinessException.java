package com.novik.intershop.exception;

public class BusinessException extends RuntimeException {
    public BusinessException(String message, String text) {
        super(message);
    }
}
