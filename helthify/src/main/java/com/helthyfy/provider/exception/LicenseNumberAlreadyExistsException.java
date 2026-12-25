package com.helthyfy.provider.exception;

public class LicenseNumberAlreadyExistsException extends RuntimeException {

    public LicenseNumberAlreadyExistsException() {
        super("A provider with this license number already exists");
    }
}
