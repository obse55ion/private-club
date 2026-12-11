package com.example.private_club.exception;

public class GuestNotFoundException extends RuntimeException{

    public GuestNotFoundException(String message){
        super(message);
    }
}
