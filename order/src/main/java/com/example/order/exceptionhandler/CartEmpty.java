package com.example.order.exceptionhandler;

public class CartEmpty extends RuntimeException{
public CartEmpty(String msg){
    super(msg);
}
}
