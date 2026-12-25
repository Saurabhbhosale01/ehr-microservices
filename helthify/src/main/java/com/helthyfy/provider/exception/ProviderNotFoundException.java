package com.helthyfy.provider.exception;

import java.util.UUID;

public class ProviderNotFoundException extends RuntimeException {

    public ProviderNotFoundException(UUID uuid) {
        super("Provider not found: " + uuid);
    }
}
