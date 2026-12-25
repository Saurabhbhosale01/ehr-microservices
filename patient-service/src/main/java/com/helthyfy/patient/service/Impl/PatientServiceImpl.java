package com.helthyfy.patient.service.Impl;

import com.helthyfy.patient.dto.PatientDto;
import com.helthyfy.patient.entity.Patient;
import com.helthyfy.patient.exception.EmailAlreadyExistsException;
import com.helthyfy.patient.exception.PatientNotFoundException;
import com.helthyfy.patient.mapper.PatientMapper;
import com.helthyfy.patient.repository.PatientRepository;
import com.helthyfy.patient.service.PatientService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    @Override
    public PatientDto createPatient(PatientDto patientDto) {
        if (patientRepository.existsByEmail(patientDto.email())) {
            throw new EmailAlreadyExistsException();
        }
        Patient patient = patientMapper.toEntity(patientDto);
        Patient savedPatient = patientRepository.save(patient);
        return patientMapper.toDto(savedPatient);
    }

    @Override
    public PatientDto updatePatient(UUID uuid, PatientDto patientDto) {
        Patient patient = findPatient(uuid);
        if (patientRepository.existsByEmailAndUuidNot(patientDto.email(), uuid)) {
            throw new EmailAlreadyExistsException();
        }
        patientMapper.updateEntity(patient, patientDto);
        Patient updatedPatient = patientRepository.save(patient);
        return patientMapper.toDto(updatedPatient);
    }

    @Override
    public PatientDto getPatient(UUID uuid) {
        Patient patient = findPatient(uuid);
        return patientMapper.toDto(patient);
    }

    @Override
    public Page<PatientDto> getPatients(Pageable pageable) {
        return patientRepository.findByArchiveFalse(pageable).map(patientMapper::toDto);
    }

    @Override
    public void archivePatient(UUID uuid) {
        Patient patient = findPatient(uuid);
        patient.setArchive(true);
        patientRepository.save(patient);
    }

    private Patient findPatient(UUID uuid) {
        return patientRepository.findByUuid(uuid)
                .orElseThrow(() -> new PatientNotFoundException(uuid));
    }
}
