package com.example.apicardealership.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BrandRequest(
        @NotBlank(message = "El nombre de la marca es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String name,

        @NotBlank(message = "El país de origen es obligatorio")
        @Size(max = 100, message = "El país no puede superar 100 caracteres")
        String country,

        @Min(value = 1800, message = "El año de fundación debe ser mayor o igual a 1800")
        @Max(value = 2100, message = "El año de fundación no es válido")
        Integer foundedYear
) {
}
