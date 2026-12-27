package com.rihem.clinic.service;

// Logged in, but not allowed: wrong role, or "not yours" (R7). REST API -> 403 Forbidden.
public class AccessDeniedException extends ValidationException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
