package com.rihem.clinic.service;

import com.rihem.clinic.model.*;
import com.rihem.clinic.repository.DoctorRepository;
import com.rihem.clinic.repository.SpecialtyRepository;
import com.rihem.clinic.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class DoctorService {

    @Inject
    private UserRepository userRepository;

    @Inject
    private SpecialtyRepository specialtyRepository;

    @Inject
    private DoctorRepository doctorRepository;

    // One transaction: the User, the (maybe new) Specialty and the Doctor
    // are saved together, or none of them is (Chapter 3, 3.4).
    @Transactional
    public Doctor signUp(String username, String password, String fullName, String phone,
                         Long specialtyId, String newSpecialtyName, int consultationMinutes) {

        // 1. Validate the input
        if (isBlank(username) || isBlank(password) || isBlank(fullName)) {
            throw new ValidationException("Username, password and full name are required");
        }
        if (password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }
        if (consultationMinutes < 10 || consultationMinutes > 120) {
            throw new ValidationException("Consultation length must be between 10 and 120 minutes");
        }
        if (userRepository.findByUsername(username.trim()) != null) {
            throw new ValidationException("This username is already taken");
        }

        // 2. Specialty: a new one typed by the doctor, or one chosen from the list
        Specialty specialty;
        if (!isBlank(newSpecialtyName)) {
            specialty = specialtyRepository.findByName(newSpecialtyName.trim());
            if (specialty == null) {
                specialty = new Specialty();
                specialty.setName(newSpecialtyName.trim());
                specialtyRepository.save(specialty);
            }
        } else if (specialtyId != null) {
            specialty = specialtyRepository.findById(specialtyId);
            if (specialty == null) {
                throw new ValidationException("Unknown specialty");
            }
        } else {
            throw new ValidationException("Choose a specialty or type a new one");
        }

        // 3. The login account: PENDING until reception approves it
        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt(12)));
        user.setFullName(fullName.trim());
        user.setPhone(phone == null ? null : phone.trim());
        user.setRole(Role.DOCTOR);
        user.setStatus(UserStatus.PENDING);
        userRepository.save(user);

        // 4. The doctor profile
        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialty(specialty);
        doctor.setConsultationMinutes(consultationMinutes);
        doctorRepository.save(doctor);
        return doctor;
    }

    // ---------- NEW in step 3d ----------

    // What a patient sees: approved doctors of one specialty
    public List<Doctor> getActiveBySpecialty(Long specialtyId) {
        return doctorRepository.findActiveBySpecialty(specialtyId);
    }

    // What the reception sees: doctors waiting for approval
    public List<Doctor> getPending() {
        return doctorRepository.findPending();
    }

    // Reception accepts: the doctor can now log in and patients can see them
    @Transactional
    public void approve(Long doctorId) {
        findPendingDoctor(doctorId).getUser().setStatus(UserStatus.ACTIVE);
        // No save() needed: the doctor is a managed entity, JPA writes the change
        // at the end of the transaction (Chapter 4 / Lab 4).
    }

    // Reception refuses: the account stays in the database but cannot log in
    @Transactional
    public void reject(Long doctorId) {
        findPendingDoctor(doctorId).getUser().setStatus(UserStatus.DISABLED);
    }

    private Doctor findPendingDoctor(Long doctorId) {
        Doctor doctor = doctorId == null ? null : doctorRepository.findById(doctorId);
        if (doctor == null) {
            throw new ValidationException("Unknown doctor");
        }
        if (doctor.getUser().getStatus() != UserStatus.PENDING) {
            throw new ValidationException("This doctor was already handled");
        }
        return doctor;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
