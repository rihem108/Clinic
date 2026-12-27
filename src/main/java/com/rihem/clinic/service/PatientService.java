package com.rihem.clinic.service;

import com.rihem.clinic.model.Role;
import com.rihem.clinic.model.User;
import com.rihem.clinic.model.UserStatus;
import com.rihem.clinic.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.LinkedHashMap;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class PatientService {

    @Inject
    private UserRepository userRepository;

    // A patient is just a User with role PATIENT.
    // ACTIVE at once: no approval needed (only doctors wait for reception).
    @Transactional
    public User register(String username, String password, String fullName, String phone) {
        // R7: collect ALL field errors, then throw once
        Map<String, String> errors = new LinkedHashMap<>();
        AccountValidator.check(username, password, fullName, userRepository, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt(12)));
        user.setFullName(fullName.trim());
        user.setPhone(phone == null ? null : phone.trim());
        user.setRole(Role.PATIENT);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        return user;
    }
}
