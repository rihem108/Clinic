package com.rihem.clinic.service;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class ValidationException extends RuntimeException {
    public ValidationException(String message) { super(message); }
}