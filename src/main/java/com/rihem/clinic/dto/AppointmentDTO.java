package com.rihem.clinic.dto;

import com.rihem.clinic.model.Appointment;
import java.time.LocalDateTime;

// The answer after a booking: what the PATIENT needs (with the code to cancel).
public class AppointmentDTO {

    private String code;
    private Long doctorId;
    private String doctorName;
    private String patientName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;

    public AppointmentDTO() {}

    public AppointmentDTO(Appointment a) {
        this.code = a.getCancellationCode();
        this.doctorId = a.getDoctor().getId();
        this.doctorName = a.getDoctor().getUser().getFullName();
        this.patientName = a.getPatient().getFullName();
        this.startTime = a.getStartTime();
        this.endTime = a.getEndTime();
        this.status = a.getStatus().name();
    }

    public String getCode() { return code; }
    public Long getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public String getPatientName() { return patientName; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getStatus() { return status; }
}
