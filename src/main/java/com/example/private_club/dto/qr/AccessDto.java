package com.example.private_club.dto.qr;

import java.util.UUID;

public record AccessDto(
        UUID token,
        String name,
        Long guestId
) {
}
