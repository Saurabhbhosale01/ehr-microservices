package com.helthyfy.patient.controller;

import com.helthyfy.patient.config.AppController;
import com.helthyfy.patient.dto.PatientDto;
import com.helthyfy.patient.config.Response;
import com.helthyfy.patient.dto.ResponseCode;
import com.helthyfy.patient.service.PatientService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class patientController extends AppController {

    private  final PatientService patientService;

    @PostMapping
    public ResponseEntity<Response> createPatient(@Valid @RequestBody PatientDto patientDto){
        PatientDto createdPatient = patientService.createPatient(patientDto);
        return data(ResponseCode.PATIENT_CREATED, createdPatient);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<Response> getPatient(@PathVariable UUID uuid) {
        return data(ResponseCode.PATIENT_FOUND, patientService.getPatient(uuid));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<Response> updatePatient(@PathVariable UUID uuid,
                                                  @Valid @RequestBody PatientDto patientDto) {
        return data(ResponseCode.PATIENT_UPDATED, patientService.updatePatient(uuid, patientDto));
    }

    @GetMapping
    public ResponseEntity<Response> getPatients(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return data(new PagedModel<>(patientService.getPatients(pageable)));
    }

    @PatchMapping("/{uuid}/archive")
    public ResponseEntity<Response> archivePatient(@PathVariable UUID uuid) {
        patientService.archivePatient(uuid);
        return success(ResponseCode.PATIENT_ARCHIVED);
    }
}
