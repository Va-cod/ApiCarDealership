package com.example.apicardealership.dto;

import java.time.LocalDateTime;

public record BrandResponse(
        Long id,
        String name,
        String country,
        Integer foundedYear,
        long carCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
