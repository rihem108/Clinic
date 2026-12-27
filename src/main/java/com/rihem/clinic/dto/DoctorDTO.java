package com.rihem.clinic.dto;

import com.rihem.clinic.model.Doctor;

// What the API shows about a doctor. NO username, phone, status or passwordHash (R5).
// The JSON provider reads the getters (Lab 5, Troubleshooting).
public class DoctorDTO {

    private Long id;
    private String fullName;
    private String specialty;
    private int consultationMinutes;

    public DoctorDTO() {}

    public DoctorDTO(Doctor doctor) {
        this.id = doctor.getId();
        this.fullName = doctor.getUser().getFullName();
        this.specialty = doctor.getSpecialty().getName();
        this.consultationMinutes = doctor.getConsultationMinutes();
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getSpecialty() { return specialty; }
    public int getConsultationMinutes() { return consultationMinutes; }
}
