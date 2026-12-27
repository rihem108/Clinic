package com.rihem.clinic.service;

// The request is correct, but the current state refuses it:
// the time is already taken, the appointment is already cancelled, less than 48h left...
// REST API -> 409 Conflict.
// It EXTENDS ValidationException, so the servlets that catch ValidationException still work.
public class ConflictException extends ValidationException {

    public ConflictException(String message) {
        super(message);
    }
}
