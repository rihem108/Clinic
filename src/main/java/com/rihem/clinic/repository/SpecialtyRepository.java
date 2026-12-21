package com.rihem.clinic.repository;

import com.rihem.clinic.model.Specialty;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class SpecialtyRepository {

    @PersistenceContext(unitName = "clinicPU")
    private EntityManager em;

    public boolean existsByName(String name) {
        Long count = em.createQuery(
                        "SELECT COUNT(s) FROM Specialty s WHERE LOWER(s.name) = LOWER(:name)", Long.class)
                .setParameter("name", name)
                .getSingleResult();
        return count > 0;
    }

    public Specialty findById(Long id) {
        return em.find(Specialty.class, id);
    }

    public Specialty findByName(String name) {
        return em.createQuery(
                        "SELECT s FROM Specialty s WHERE LOWER(s.name) = LOWER(:name)", Specialty.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<Specialty> findAll() {
        return em.createQuery(
                        "SELECT s FROM Specialty s ORDER BY s.name", Specialty.class)
                .getResultList();
    }

    public void save(Specialty s) {
        em.persist(s);
    }
}