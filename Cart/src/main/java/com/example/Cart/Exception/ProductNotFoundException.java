package com.example.Cart.Exception;

public class ProductNotFoundException extends RuntimeException{
    public ProductNotFoundException(String s){
        super(s);
    }
    
}
