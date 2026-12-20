package com.rihem.clinic.service;

import com.rihem.clinic.model.*;
import com.rihem.clinic.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import org.mindrot.jbcrypt.BCrypt;

@Singleton
@Startup
public class DataSeeder {

    @Inject
    private UserRepository userRepository;

    @PostConstruct
    public void seed() {
        createUser("reception", "Reception123", "Roua", Role.RECEPTION);
        createUser("doctor", "Doctor123", "Dr.Kefi", Role.DOCTOR);
        createUser("patient", "Patient123", "Rihem", Role.PATIENT);
    }

    private void createUser(String username, String password, String fullName, Role role) {
        if (userRepository.findByUsername(username) != null) {
            return;
        }
        User u = new User();
        u.setUsername(username);
        u.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt(12)));
        u.setFullName(fullName);
        u.setRole(role);
        u.setStatus(UserStatus.ACTIVE);
        userRepository.save(u);
    }
}