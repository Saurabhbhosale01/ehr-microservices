package com.helthyfy.patient.exception;

import com.helthyfy.patient.config.AppController;
import com.helthyfy.patient.config.Response;
import com.helthyfy.patient.dto.ResponseCode;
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

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<Response> handlePatientNotFound(PatientNotFoundException ex) {
        return error(ResponseCode.PATIENT_NOT_FOUND);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Response> handleEmailExists(EmailAlreadyExistsException ex) {
        return error(ResponseCode.EMAIL_ALREADY_EXISTS);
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
        throw ex;
    }
}
