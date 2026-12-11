package com.example.private_club.dto.qr;

import jakarta.validation.constraints.NotNull;

public record UpdateQrCodeRequest(@NotNull Boolean active) {}
