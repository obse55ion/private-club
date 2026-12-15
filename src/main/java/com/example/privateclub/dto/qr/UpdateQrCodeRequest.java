package com.example.privateclub.dto.qr;

import jakarta.validation.constraints.NotNull;

public record UpdateQrCodeRequest(
        @NotNull Boolean active
) {}
