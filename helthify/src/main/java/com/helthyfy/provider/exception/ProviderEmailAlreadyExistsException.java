package com.helthyfy.provider.exception;

public class ProviderEmailAlreadyExistsException extends RuntimeException {

    public ProviderEmailAlreadyExistsException() {
        super("A provider with this email already exists");
    }
}
