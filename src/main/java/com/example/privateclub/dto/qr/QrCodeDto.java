package com.example.privateclub.dto.qr;

import java.time.LocalDateTime;
import java.util.UUID;


public record QrCodeDto(
        UUID id,
        boolean active,
        LocalDateTime createdAt,
        Long guestId
) {
}
