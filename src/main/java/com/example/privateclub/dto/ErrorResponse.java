package com.example.privateclub.dto;

public record ErrorResponse(
        int status,
        String message
) {

}
