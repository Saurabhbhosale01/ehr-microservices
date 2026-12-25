package com.helthyfy.patient.exception;

import java.util.UUID;

public class PatientNotFoundException extends RuntimeException {

    public PatientNotFoundException(UUID uuid) {
        super("Patient not found: " + uuid);
    }
}
