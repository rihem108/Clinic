package com.rihem.clinic.service;

import com.rihem.clinic.model.User;
import com.rihem.clinic.model.UserStatus;
import com.rihem.clinic.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class AuthService {

    @Inject
    private UserRepository userRepository;

    public User authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ValidationException("Username and password are required");
        }
        User user = userRepository.findByUsername(username.trim());

        if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new ValidationException("Invalid username or password");
        }
        if (user.getStatus() == UserStatus.PENDING) {
            throw new ValidationException("Your account is waiting for reception approval");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ValidationException("This account is disabled");
        }
        return user;
    }
}
