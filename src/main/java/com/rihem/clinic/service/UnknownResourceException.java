package com.rihem.clinic.service;

// The doctor, the patient or the appointment does not exist. REST API -> 404 Not Found.
public class UnknownResourceException extends ValidationException {

    public UnknownResourceException(String message) {
        super(message);
    }
}
