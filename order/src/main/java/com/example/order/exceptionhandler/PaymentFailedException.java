package com.example.order.exceptionhandler;

/**
 * PaymentFailedException
 */
public class PaymentFailedException extends RuntimeException{
    public PaymentFailedException(String s){
        super(s);
    }

}
