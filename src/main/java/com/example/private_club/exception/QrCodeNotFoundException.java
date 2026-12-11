package com.example.private_club.exception;


public class QrCodeNotFoundException extends RuntimeException{

    public QrCodeNotFoundException(String msg){
        super(msg);
    }
}
