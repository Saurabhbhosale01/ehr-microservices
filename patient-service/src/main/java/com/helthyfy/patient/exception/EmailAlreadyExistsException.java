package com.helthyfy.patient.exception;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException() {
        super("A patient with this email already exists");
    }
}
