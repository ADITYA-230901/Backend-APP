package com.example.order.exceptionhandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
@ExceptionHandler({
    UserNotFoundException.class,
    ProductNotFounndException.class,
    CartEmpty.class,
    Outofstock.class,
    PaymentFailedException.class
   })
   public ResponseEntity<String> handleExceptions (RuntimeException e){
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
   }
    
}
