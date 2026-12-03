package com.example.apicardealership.dto;

import com.example.apicardealership.entity.CarStatus;
import jakarta.validation.constraints.NotNull;

public record CarStatusUpdateRequest(
        @NotNull(message = "El estado es obligatorio")
        CarStatus status
) {
}
