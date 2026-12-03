package com.example.apicardealership.dto;

import com.example.apicardealership.entity.CarStatus;
import com.example.apicardealership.entity.FuelType;
import com.example.apicardealership.entity.TransmissionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CarRequest(
        @NotBlank(message = "El modelo es obligatorio")
        @Size(max = 100, message = "El modelo no puede superar 100 caracteres")
        String model,

        @NotNull(message = "El año es obligatorio")
        @Min(value = 1886, message = "El año debe ser mayor o igual a 1886")
        @Max(value = 2100, message = "El año no es válido")
        Integer year,

        @NotBlank(message = "El color es obligatorio")
        @Size(max = 50, message = "El color no puede superar 50 caracteres")
        String color,

        @NotBlank(message = "El VIN es obligatorio")
        @Size(min = 5, max = 17, message = "El VIN debe tener entre 5 y 17 caracteres")
        String vin,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 10, fraction = 2, message = "El precio debe tener máximo 10 dígitos enteros y 2 decimales")
        BigDecimal price,

        @NotNull(message = "El kilometraje es obligatorio")
        @Min(value = 0, message = "El kilometraje no puede ser negativo")
        Integer mileage,

        @NotNull(message = "El tipo de combustible es obligatorio")
        FuelType fuelType,

        @NotNull(message = "El tipo de transmisión es obligatorio")
        TransmissionType transmission,

        CarStatus status,

        @NotNull(message = "El id de la marca es obligatorio")
        Long brandId
) {
}
