package com.rihem.clinic.repository;

import com.rihem.clinic.model.Appointment;
import com.rihem.clinic.model.AppointmentStatus;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class AppointmentRepository {

    @PersistenceContext(unitName = "clinicPU")
    private EntityManager em;

    // THE overlap rule from the design note (half-open intervals):
    // existing.start < requested.end AND existing.end > requested.start
    // Only BOOKED appointments count (a cancelled one frees the time).
    public boolean existsOverlapping(Long doctorId, LocalDateTime start, LocalDateTime end) {
        Long count = em.createQuery(
                        "SELECT COUNT(a) FROM Appointment a " +
                                "WHERE a.doctor.id = :doctorId AND a.status = :status " +
                                "AND a.startTime < :end AND a.endTime > :start", Long.class)
                .setParameter("doctorId", doctorId)
                .setParameter("status", AppointmentStatus.BOOKED)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
        return count > 0;
    }

    public boolean existsOverlappingForPatient(Long patientId, LocalDateTime start, LocalDateTime end) {
        Long count = em.createQuery(
                        "SELECT COUNT(a) FROM Appointment a " +
                                "WHERE a.patient.id = :patientId AND a.status = :status " +
                                "AND a.startTime < :end AND a.endTime > :start", Long.class)
                .setParameter("patientId", patientId)
                .setParameter("status", AppointmentStatus.BOOKED)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
        return count > 0;
    }

    // The booked appointments of one doctor between two times (e.g. one day)
    public List<Appointment> findBookedByDoctorBetween(Long doctorId, LocalDateTime from, LocalDateTime to) {
        return em.createQuery(
                        "SELECT a FROM Appointment a " +
                                "WHERE a.doctor.id = :doctorId AND a.status = :status " +
                                "AND a.startTime < :to AND a.endTime > :from " +
                                "ORDER BY a.startTime", Appointment.class)
                .setParameter("doctorId", doctorId)
                .setParameter("status", AppointmentStatus.BOOKED)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    // ---------- NEW in 3e-3 ----------

    public Appointment findById(Long id) {
        return em.find(Appointment.class, id);
    }

    // Patient: all my appointments, newest first
    public List<Appointment> findByPatient(Long patientId) {
        return em.createQuery(
                        "SELECT a FROM Appointment a WHERE a.patient.id = :patientId " +
                                "ORDER BY a.startTime DESC", Appointment.class)
                .setParameter("patientId", patientId)
                .getResultList();
    }

    // Reception: find one appointment by its booking code
    public Appointment findByCode(String code) {
        return em.createQuery(
                        "SELECT a FROM Appointment a WHERE a.cancellationCode = :code", Appointment.class)
                .setParameter("code", code)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    // Reception: all booked appointments from now on
    public List<Appointment> findUpcomingBooked(LocalDateTime now) {
        return em.createQuery(
                        "SELECT a FROM Appointment a WHERE a.status = :status AND a.startTime > :now " +
                                "ORDER BY a.startTime", Appointment.class)
                .setParameter("status", AppointmentStatus.BOOKED)
                .setParameter("now", now)
                .getResultList();
    }

    // NEW (3e-6) Doctor: all my booked appointments from now on
    public List<Appointment> findUpcomingBookedByDoctor(Long doctorId, LocalDateTime now) {
        return em.createQuery(
                        "SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
                                "AND a.status = :status AND a.startTime > :now ORDER BY a.startTime", Appointment.class)
                .setParameter("doctorId", doctorId)
                .setParameter("status", AppointmentStatus.BOOKED)
                .setParameter("now", now)
                .getResultList();
    }

    public void save(Appointment appointment) {
        em.persist(appointment);
    }
}
