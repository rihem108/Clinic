package com.rihem.clinic.service;

import com.rihem.clinic.model.Role;
import com.rihem.clinic.model.User;
import com.rihem.clinic.model.UserStatus;
import com.rihem.clinic.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class ReceptionService {

    @Inject
    private UserRepository userRepository;

    // Only a logged-in reception can call this (the filter protects /reception/*).
    // Nobody can become reception from the public sign-up page.
    @Transactional
    public User createReception(String username, String password, String fullName, String phone) {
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
        user.setRole(Role.RECEPTION);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        return user;
    }

    // ---------- NEW in 5a: disable / enable accounts ----------

    public List<User> getAllAccounts() {
        return userRepository.findAll();
    }

    // Reception can disable an ACTIVE account (it cannot log in any more)
    // and enable a DISABLED one again. PENDING doctors are handled on the approval page.
    @Transactional
    public void changeStatus(Long receptionUserId, Long targetUserId, boolean enable) {
        User user = targetUserId == null ? null : userRepository.findById(targetUserId);
        if (user == null) {
            throw new ValidationException("Unknown account");                 // "not found"
        }
        if (user.getId().equals(receptionUserId)) {
            throw new ValidationException("You cannot disable your own account");
        }
        if (enable && user.getStatus() == UserStatus.DISABLED) {
            user.setStatus(UserStatus.ACTIVE);
        } else if (!enable && user.getStatus() == UserStatus.ACTIVE) {
            user.setStatus(UserStatus.DISABLED);
        } else {
            throw new ValidationException("This account cannot be changed here");
        }
        // managed entity: saved at the end of the transaction
    }
}
