package com.example.private_club.dto;

import java.util.UUID;

public record AccessDto(
    Long guestId,
    String guestName,
    UUID newQRcode
) {
}
