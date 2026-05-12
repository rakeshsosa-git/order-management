package com.javarakesh.order_book.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CustomException extends RuntimeException{

    private final String message;
    private final HttpStatus status;

    public CustomException(String message){
        this.message=message;
        this.status=HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
