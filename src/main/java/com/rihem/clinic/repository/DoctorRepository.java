package com.rihem.clinic.repository;

import com.rihem.clinic.model.Doctor;
import com.rihem.clinic.model.UserStatus;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class DoctorRepository {

    @PersistenceContext(unitName = "clinicPU")
    private EntityManager em;

    public Doctor findById(Long id) {
        return em.find(Doctor.class, id);
    }

    // Only approved (ACTIVE) doctors of one specialty: what a patient may see.
    public List<Doctor> findActiveBySpecialty(Long specialtyId) {
        return em.createQuery(
                        "SELECT d FROM Doctor d " +
                                "WHERE d.specialty.id = :specialtyId AND d.user.status = :status " +
                                "ORDER BY d.user.fullName", Doctor.class)
                .setParameter("specialtyId", specialtyId)
                .setParameter("status", UserStatus.ACTIVE)
                .getResultList();
    }

    // NEW (3e-2): read the doctor AND lock the row (SELECT ... FOR UPDATE).
    // A second transaction asking for the same lock WAITS until the first one ends.
    public Doctor findByIdForUpdate(Long id) {
        return em.find(Doctor.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    // NEW (3e-1): the doctor profile of the logged-in user
    public Doctor findByUserId(Long userId) {
        return em.createQuery(
                        "SELECT d FROM Doctor d WHERE d.user.id = :userId", Doctor.class)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    // doctors who signed up and wait for reception (oldest first).
    public List<Doctor> findPending() {
        return em.createQuery(
                        "SELECT d FROM Doctor d WHERE d.user.status = :status ORDER BY d.id", Doctor.class)
                .setParameter("status", UserStatus.PENDING)
                .getResultList();
    }

    // NEW (3e-4): every approved doctor, for the reception's booking page
    public List<Doctor> findAllActive() {
        return em.createQuery(
                        "SELECT d FROM Doctor d WHERE d.user.status = :status " +
                                "ORDER BY d.specialty.name, d.user.fullName", Doctor.class)
                .setParameter("status", UserStatus.ACTIVE)
                .getResultList();
    }

    public void save(Doctor doctor) {
        em.persist(doctor);
    }
}
