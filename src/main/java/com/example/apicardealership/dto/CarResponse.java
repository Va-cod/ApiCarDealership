package com.example.apicardealership.dto;

import com.example.apicardealership.entity.CarStatus;
import com.example.apicardealership.entity.FuelType;
import com.example.apicardealership.entity.TransmissionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CarResponse(
        Long id,
        String model,
        Integer year,
        String color,
        String vin,
        BigDecimal price,
        Integer mileage,
        FuelType fuelType,
        TransmissionType transmission,
        CarStatus status,
        BrandSummary brand,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
