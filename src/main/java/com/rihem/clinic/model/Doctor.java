package com.rihem.clinic.model;

import jakarta.persistence.*;

@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @GeneratedValue
    private Long id;

    // Many doctors belong to one specialty (owns the foreign key specialty_id).
    @ManyToOne
    @JoinColumn(name = "specialty_id", nullable = false)
    private Specialty specialty;

    // The doctor's login account. unique = true: one account = one doctor profile.
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private int consultationMinutes;

    public Doctor() {}

    public Long getId() { return id; }

    public Specialty getSpecialty() { return specialty; }
    public void setSpecialty(Specialty specialty) { this.specialty = specialty; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public int getConsultationMinutes() { return consultationMinutes; }
    public void setConsultationMinutes(int consultationMinutes) { this.consultationMinutes = consultationMinutes; }
}
