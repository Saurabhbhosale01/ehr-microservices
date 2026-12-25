package com.helthyfy.provider.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public record ProviderDto(
       UUID id,
       @NotBlank @Size(max = 100)
       String firstName,
       @NotBlank @Size(max = 100)
       String lastName,
       @NotNull
       Specialty specialty,
       @NotBlank @Size(max = 50)
       String licenseNumber,
       @NotBlank @Email @Size(max = 255)
       String email,
       @Size(max = 20)
       String phone,
       Instant createdAt,
       Instant updatedAt
) {}
