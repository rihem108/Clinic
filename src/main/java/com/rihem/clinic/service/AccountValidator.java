package com.rihem.clinic.service;

import com.rihem.clinic.repository.UserRepository;
import java.util.Map;

// Validator class (R7): the account rules in ONE place, used by
// PatientService, DoctorService and ReceptionService.
// It does not throw: it ADDS messages to the map, so the user sees every problem at once.
public class AccountValidator {

    private AccountValidator() {}

    public static void check(String username, String password, String fullName,
                             UserRepository userRepository, Map<String, String> errors) {
        if (isBlank(fullName)) {
            errors.put("fullName", "Full name is required");
        }
        if (isBlank(username)) {
            errors.put("username", "Username is required");
        } else if (!username.trim().matches("[A-Za-z0-9._-]{3,30}")) {
            errors.put("username", "3 to 30 characters: letters, numbers, . _ -");
        } else if (userRepository.findByUsername(username.trim()) != null) {
            errors.put("username", "This username is already taken");
        }
        if (isBlank(password)) {
            errors.put("password", "Password is required");
        } else if (password.length() < 8) {
            errors.put("password", "At least 8 characters");
        }
    }

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
