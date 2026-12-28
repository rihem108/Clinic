package com.rihem.clinic.service;

// Logged in, but not allowed:
public class AccessDeniedException extends ValidationException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
