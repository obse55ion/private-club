package com.example.privateclub.exception;

public class GuestNotFoundException extends RuntimeException{

    public GuestNotFoundException(String message){
        super(message);
    }
}
