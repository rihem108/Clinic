package com.rihem.clinic.repository;

import com.rihem.clinic.model.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import jakarta.persistence.LockModeType;

@Stateless
public class UserRepository {

    @PersistenceContext(unitName = "clinicPU")
    private EntityManager em;

    public User findByUsername(String username) {
        return em.createQuery(
                        "SELECT u FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    //every account, for the reception's Accounts page
    public List<User> findAll() {
        return em.createQuery("SELECT u FROM User u ORDER BY u.role, u.fullName", User.class)
                .getResultList();
    }

    public User findById(Long id) {
        return em.find(User.class, id);
    }
    public User findByIdForUpdate(Long id) {
        return em.find(User.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public void save(User user) {
        em.persist(user);
    }
}