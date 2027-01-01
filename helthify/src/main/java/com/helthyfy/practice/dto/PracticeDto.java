package com.helthyfy.practice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public record PracticeDto(
        UUID id,
        @NotBlank @Size(max = 150)
        String name,
        @NotBlank @Email @Size(max = 255)
        String email,
        @Size(max = 20)
        String phone,
        @Size(max = 255)
        String addressLine1,
        @Size(max = 255)
        String addressLine2,
        @Size(max = 100)
        String city,
        @Size(max = 100)
        String state,
        @Size(max = 20)
        String zipCode,
        @Size(max = 100)
        String country,
        PracticeStatus status,
        Instant createdAt,
        Instant updatedAt
) {}
