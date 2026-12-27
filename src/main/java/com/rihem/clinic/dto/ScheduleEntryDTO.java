package com.rihem.clinic.dto;

import com.rihem.clinic.model.Appointment;
import java.time.LocalDateTime;

// One line of the daily schedule, for STAFF only (doctor or reception): it shows the
// patient's phone. No cancellation code here: a doctor does not cancel.
public class ScheduleEntryDTO {

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String patientName;
    private String patientPhone;

    public ScheduleEntryDTO() {}

    public ScheduleEntryDTO(Appointment a) {
        this.startTime = a.getStartTime();
        this.endTime = a.getEndTime();
        this.patientName = a.getPatient().getFullName();
        this.patientPhone = a.getPatient().getPhone();
    }

    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getPatientName() { return patientName; }
    public String getPatientPhone() { return patientPhone; }
}
