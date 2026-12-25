package com.helthyfy.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PatientDto(
       UUID id,
       @NotBlank @Size(max = 100)
       String firstName,
       @NotBlank @Size(max = 100)
       String lastName,
       @NotNull @PastOrPresent
       LocalDate dateOfBirth,
       @NotNull
       Gender gender,
       @NotBlank @Email @Size(max = 255)
       String email,
       @Size(max = 20)
       String phone,
       Instant createdAt,
       Instant updatedAt
) {}
