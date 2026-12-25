package com.helthyfy.patient.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ResponseCode {

    ENTITY(HttpStatus.OK, "Data fetched successfully"),
    PATIENT_CREATED(HttpStatus.CREATED, "Patient created successfully"),
    PATIENT_FOUND(HttpStatus.OK, "Patient found successfully"),
    PATIENT_UPDATED(HttpStatus.OK, "Patient updated successfully"),
    PATIENT_ARCHIVED(HttpStatus.OK, "Patient archived successfully"),
    PATIENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Patient not found"),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "A patient with this email already exists"),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Some fields are invalid");

    private final HttpStatus status;
    private final String message;
}
