package com.example.privateclub.dto.qr;

import jakarta.validation.constraints.NotNull;

public record CreateQrCodeRequest(
        @NotNull Long guestId
) {
}
