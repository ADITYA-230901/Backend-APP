package com.example.Cart.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({
        ProductNotFoundException.class,
        UserNotFoundException.class,
        NoItemsFoundException.class,
        AnyException.class
    })
    public ResponseEntity<String> handleNotFound(
            RuntimeException ex){

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }
    
}
