package com.example.private_club.dto.qr;

import java.time.LocalDateTime;
import java.util.UUID;


public record QRcodeDto(
        UUID id,
        boolean active,
        LocalDateTime createdAt,
        Long guestId
) {
}
