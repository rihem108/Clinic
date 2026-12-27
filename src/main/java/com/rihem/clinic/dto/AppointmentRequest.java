package com.rihem.clinic.dto;

// The JSON that the client sends to POST /api/appointments (like OrderRequest in Lab 5).
// startTime is a String: AppointmentResource parses it, so a bad date gives a clear 400.
public class AppointmentRequest {

    private Long doctorId;
    private String startTime;         // "2026-12-28T09:30"
    private String patientUsername;   // only used when RECEPTION books for a patient

    public AppointmentRequest() {}

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getPatientUsername() { return patientUsername; }
    public void setPatientUsername(String patientUsername) { this.patientUsername = patientUsername; }
}
