package com.rihem.clinic.service;

import jakarta.ejb.ApplicationException;
import java.util.LinkedHashMap;
import java.util.Map;

// rollback = true: the transaction is rolled back, and the EJB container
// gives the exception to the servlet as it is (not wrapped in EJBException).
@ApplicationException(rollback = true)
public class ValidationException extends RuntimeException {

    // field name -> message, e.g. "username" -> "This username is already taken"
    private final Map<String, String> fieldErrors;

    // One general message (shown at the top of the page)
    public ValidationException(String message) {
        super(message);
        this.fieldErrors = new LinkedHashMap<>();
    }

    // NEW: several messages, one per field (shown under each field)
    public ValidationException(Map<String, String> fieldErrors) {
        super("Please correct the fields in red");
        this.fieldErrors = new LinkedHashMap<>(fieldErrors);
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
