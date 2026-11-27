package com.example.order.exceptionhandler;

public class UserNotFoundException extends RuntimeException{
public UserNotFoundException(String s){
    super(s);
}
}
