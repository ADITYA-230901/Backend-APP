package com.example.order.exceptionhandler;

public class Outofstock extends RuntimeException{
 public Outofstock(String s){
    super(s);
 }
}
