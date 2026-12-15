package com.example.privateclub.dto.qr;

import java.util.UUID;

public record AccessDto(
        UUID token,
        String name,
        Long guestId
) {
}
