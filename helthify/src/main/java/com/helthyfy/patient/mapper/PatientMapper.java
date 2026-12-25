package com.helthyfy.patient.mapper;

import com.helthyfy.patient.dto.PatientDto;
import com.helthyfy.patient.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public PatientDto toDto(Patient patient) {
        return new PatientDto(
                patient.getUuid(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getEmail(),
                patient.getPhone(),
                patient.getCreatedAt(),
                patient.getUpdatedAt());
    }

    public Patient toEntity(PatientDto dto) {
        return Patient.builder()
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .dateOfBirth(dto.dateOfBirth())
                .gender(dto.gender())
                .email(dto.email())
                .phone(dto.phone())
                .build();
    }

    public Patient updateEntity(Patient patient, PatientDto dto) {
        patient.setFirstName(dto.firstName());
        patient.setLastName(dto.lastName());
        patient.setDateOfBirth(dto.dateOfBirth());
        patient.setGender(dto.gender());
        patient.setEmail(dto.email());
        patient.setPhone(dto.phone());
        return patient;
    }
}
