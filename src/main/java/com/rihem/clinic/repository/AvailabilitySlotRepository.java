package com.rihem.clinic.repository;

import com.rihem.clinic.model.AvailabilitySlot;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class AvailabilitySlotRepository {

    @PersistenceContext(unitName = "clinicPU")
    private EntityManager em;

    public AvailabilitySlot findById(Long id) {
        return em.find(AvailabilitySlot.class, id);
    }

    // The doctor's windows that are not finished yet, in time order
    public List<AvailabilitySlot> findUpcomingByDoctor(Long doctorId, LocalDateTime now) {
        return em.createQuery(
                        "SELECT s FROM AvailabilitySlot s " +
                                "WHERE s.doctor.id = :doctorId AND s.endTime > :now " +
                                "ORDER BY s.startTime", AvailabilitySlot.class)
                .setParameter("doctorId", doctorId)
                .setParameter("now", now)
                .getResultList();
    }

    // NEW (3e-2): the windows of one doctor between two times (e.g. one day)
    public List<AvailabilitySlot> findByDoctorBetween(Long doctorId, LocalDateTime from, LocalDateTime to) {
        return em.createQuery(
                        "SELECT s FROM AvailabilitySlot s " +
                                "WHERE s.doctor.id = :doctorId AND s.startTime < :to AND s.endTime > :from " +
                                "ORDER BY s.startTime", AvailabilitySlot.class)
                .setParameter("doctorId", doctorId)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    // Same overlap rule as the design note (half-open intervals):
    // existing.start < new.end AND existing.end > new.start
    public boolean existsOverlapping(Long doctorId, LocalDateTime start, LocalDateTime end) {
        Long count = em.createQuery(
                        "SELECT COUNT(s) FROM AvailabilitySlot s " +
                                "WHERE s.doctor.id = :doctorId " +
                                "AND s.startTime < :end AND s.endTime > :start", Long.class)
                .setParameter("doctorId", doctorId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
        return count > 0;
    }

    public void save(AvailabilitySlot slot) {
        em.persist(slot);
    }

    public void delete(AvailabilitySlot slot) {
        em.remove(slot);   // slot comes from findById in the same transaction, so it is managed
    }
}
