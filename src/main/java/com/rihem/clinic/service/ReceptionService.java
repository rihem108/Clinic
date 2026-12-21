package com.rihem.clinic.service;

import com.rihem.clinic.model.Role;
import com.rihem.clinic.model.User;
import com.rihem.clinic.model.UserStatus;
import com.rihem.clinic.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class ReceptionService {

    @Inject
    private UserRepository userRepository;

    // Only a logged-in reception can call this (the filter protects /reception/*).
    // Nobody can become reception from the public sign-up page.
    @Transactional
    public User createReception(String username, String password, String fullName, String phone) {
        if (isBlank(username) || isBlank(password) || isBlank(fullName)) {
            throw new ValidationException("Username, password and full name are required");
        }
        if (password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }
        if (userRepository.findByUsername(username.trim()) != null) {
            throw new ValidationException("This username is already taken");
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt(12)));
        user.setFullName(fullName.trim());
        user.setPhone(phone == null ? null : phone.trim());
        user.setRole(Role.RECEPTION);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        return user;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
