package com.rihem.clinic.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "specialties")
public class Specialty {

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;@OneToMany(mappedBy = "specialty")
    private List<Doctor> doctors;

    public List<Doctor> getDoctors() { return doctors; }



    public Specialty() {}

    public Specialty(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}