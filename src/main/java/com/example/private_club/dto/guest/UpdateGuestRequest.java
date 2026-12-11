package com.example.private_club.dto.guest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateGuestRequest(
        @NotBlank(message = "Имя гостя обязательно")
        @Size(max = 255, message = "Имя гостя не должно превышать 255 символов")
        String name
) {
}
