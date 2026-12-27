package com.helthyfy.common.exception;

import com.helthyfy.common.config.AppController;
import com.helthyfy.common.config.Response;
import com.helthyfy.common.dto.ResponseCode;
import com.helthyfy.patient.exception.EmailAlreadyExistsException;
import com.helthyfy.patient.exception.PatientNotFoundException;
import com.helthyfy.provider.exception.LicenseNumberAlreadyExistsException;
import com.helthyfy.provider.exception.ProviderEmailAlreadyExistsException;
import com.helthyfy.provider.exception.ProviderNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler extends AppController {

    // Handles all our own errors. The ResponseCode holds the status and message.
    @ExceptionHandler(HelthifyException.class)
    public ResponseEntity<Response> handleHelthifyException(HelthifyException ex) {
        return error(ex.getCode());
    }

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<Response> handlePatientNotFound(PatientNotFoundException ex) {
        return error(ResponseCode.PATIENT_NOT_FOUND);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Response> handleEmailExists(EmailAlreadyExistsException ex) {
        return error(ResponseCode.EMAIL_ALREADY_EXISTS);
    }

    @ExceptionHandler(ProviderNotFoundException.class)
    public ResponseEntity<Response> handleProviderNotFound(ProviderNotFoundException ex) {
        return error(ResponseCode.PROVIDER_NOT_FOUND);
    }

    @ExceptionHandler(ProviderEmailAlreadyExistsException.class)
    public ResponseEntity<Response> handleProviderEmailExists(ProviderEmailAlreadyExistsException ex) {
        return error(ResponseCode.PROVIDER_EMAIL_ALREADY_EXISTS);
    }

    @ExceptionHandler(LicenseNumberAlreadyExistsException.class)
    public ResponseEntity<Response> handleLicenseNumberExists(LicenseNumberAlreadyExistsException ex) {
        return error(ResponseCode.LICENSE_NUMBER_ALREADY_EXISTS);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Response> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return data(ResponseCode.VALIDATION_FAILED, errors);
    }

    // Two requests with the same email can both pass the service check;
    // the database constraint stops the second one.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Response> handleDataIntegrity(DataIntegrityViolationException ex) {
        String cause = ex.getMostSpecificCause().getMessage();
        if (cause != null && cause.contains("uk_patients_email")) {
            return error(ResponseCode.EMAIL_ALREADY_EXISTS);
        }
        if (cause != null && cause.contains("uk_providers_email")) {
            return error(ResponseCode.PROVIDER_EMAIL_ALREADY_EXISTS);
        }
        if (cause != null && cause.contains("uk_providers_license_number")) {
            return error(ResponseCode.LICENSE_NUMBER_ALREADY_EXISTS);
        }
        if (cause != null && (cause.contains("uk_practices_name") || cause.contains("uk_practices_schema_name"))) {
            return error(ResponseCode.PRACTICE_NAME_ALREADY_EXISTS);
        }
        throw ex;
    }
}
