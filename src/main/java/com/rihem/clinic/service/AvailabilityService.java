package com.rihem.clinic.service;

import com.rihem.clinic.model.AvailabilitySlot;
import com.rihem.clinic.model.Doctor;
import com.rihem.clinic.repository.AppointmentRepository;
import com.rihem.clinic.repository.AvailabilitySlotRepository;
import com.rihem.clinic.repository.DoctorRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Stateless
public class AvailabilityService {

    @Inject
    private AvailabilitySlotRepository slotRepository;

    @Inject
    private DoctorRepository doctorRepository;

    @Inject
    private AppointmentRepository appointmentRepository;

    // The windows of the logged-in doctor (userId comes from CurrentUser)
    public List<AvailabilitySlot> getMySlots(Long userId) {
        Doctor doctor = findDoctor(userId);
        return slotRepository.findUpcomingByDoctor(doctor.getId(), LocalDateTime.now());
    }

    @Transactional
    public void add(Long userId, LocalDate date, LocalTime from, LocalTime to) {
        Doctor doctor = findDoctor(userId);

        if (date == null || from == null || to == null) {
            throw new ValidationException("Date, start and end are required");
        }
        LocalDateTime start = LocalDateTime.of(date, from);
        LocalDateTime end = LocalDateTime.of(date, to);

        // Business rules: in the service, never in the servlet or JSP
        if (!end.isAfter(start)) {
            throw new ValidationException("The end must be after the start");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new ValidationException("The window must be in the future");
        }
        if (end.isBefore(start.plusMinutes(doctor.getConsultationMinutes()))) {
            throw new ValidationException("The window is shorter than one consultation ("
                    + doctor.getConsultationMinutes() + " min)");
        }
        if (slotRepository.existsOverlapping(doctor.getId(), start, end)) {
            throw new ValidationException("This window overlaps another of your windows");
        }

        AvailabilitySlot slot = new AvailabilitySlot();
        slot.setDoctor(doctor);
        slot.setStartTime(start);
        slot.setEndTime(end);
        slotRepository.save(slot);
    }

    @Transactional
    public void remove(Long userId, Long slotId) {
        Doctor doctor = findDoctor(userId);
        AvailabilitySlot slot = slotId == null ? null : slotRepository.findById(slotId);
        // A doctor may remove ONLY their own windows (R6: check ownership on the server)
        if (slot == null || !slot.getDoctor().getId().equals(doctor.getId())) {
            throw new ValidationException("Unknown availability window");
        }
        // NEW (3e-3): do not leave booked patients outside any window
        if (appointmentRepository.existsOverlapping(doctor.getId(), slot.getStartTime(), slot.getEndTime())) {
            throw new ValidationException("This window has booked appointments. Cancel them first");
        }
        slotRepository.delete(slot);
    }

    private Doctor findDoctor(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId);
        if (doctor == null) {
            throw new ValidationException("No doctor profile for this account");
        }
        return doctor;
    }
}
