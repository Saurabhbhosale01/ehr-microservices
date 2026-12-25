package com.helthyfy.patient.service;

import com.helthyfy.patient.dto.PatientDto;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PatientService {

    PatientDto createPatient(PatientDto patientDto);
    PatientDto updatePatient(UUID uuid, PatientDto patientDto);

    PatientDto getPatient(UUID uuid);

    Page<PatientDto> getPatients(Pageable pageable);

    void archivePatient(UUID uuid);
}
