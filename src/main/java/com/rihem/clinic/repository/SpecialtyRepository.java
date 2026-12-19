package com.rihem.clinic.repository;

import com.rihem.clinic.entity.Specialty;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class SpecialtyRepository {

    @PersistenceContext
    private EntityManager em;

    public List<Specialty> findAll() {
        return em.createQuery(
                        "SELECT s FROM Specialty s ORDER BY s.name", Specialty.class)
                .getResultList();
    }

    public void save(Specialty s) {
        em.persist(s);
    }
}