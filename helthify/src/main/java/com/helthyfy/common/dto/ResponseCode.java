package com.helthyfy.common.dto;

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
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Some fields are invalid"),
    PROVIDER_CREATED(HttpStatus.CREATED, "Provider created successfully"),
    PROVIDER_FOUND(HttpStatus.OK, "Provider found successfully"),
    PROVIDER_UPDATED(HttpStatus.OK, "Provider updated successfully"),
    PROVIDER_ARCHIVED(HttpStatus.OK, "Provider archived successfully"),
    PROVIDER_NOT_FOUND(HttpStatus.NOT_FOUND, "Provider not found"),
    PROVIDER_EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "A provider with this email already exists"),
    LICENSE_NUMBER_ALREADY_EXISTS(HttpStatus.CONFLICT, "A provider with this license number already exists"),
    PRACTICE_CREATED(HttpStatus.CREATED, "Practice created successfully"),
    PRACTICE_FOUND(HttpStatus.OK, "Practice found successfully"),
    PRACTICE_NOT_FOUND(HttpStatus.NOT_FOUND, "Practice not found"),
    PRACTICE_NAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "A practice with this name already exists"),
    PRACTICE_NAME_INVALID(HttpStatus.BAD_REQUEST, "This practice name cannot be used"),
    PRACTICE_SETUP_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "Practice setup failed");

    private final HttpStatus status;
    private final String message;
}
