package com.example.shopping.common;

import lombok.Data;

@Data
public class BusinessException extends RuntimeException {

    private String message;

    public BusinessException(String message) {
        super(message);
        this.message = message;
    }
}