package com.rihem.clinic.service;

import com.rihem.clinic.model.*;
import com.rihem.clinic.repository.AppointmentRepository;
import com.rihem.clinic.repository.AvailabilitySlotRepository;
import com.rihem.clinic.repository.DoctorRepository;
import com.rihem.clinic.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Stateless
public class AppointmentService {

    @Inject
    private AppointmentRepository appointmentRepository;

    @Inject
    private AvailabilitySlotRepository slotRepository;

    @Inject
    private DoctorRepository doctorRepository;

    @Inject
    private UserRepository userRepository;

    public Doctor getActiveDoctor(Long doctorId) {
        Doctor doctor = doctorId == null ? null : doctorRepository.findById(doctorId);
        if (doctor == null || doctor.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new UnknownResourceException("Unknown doctor");
        }
        return doctor;
    }

    // FREE SLOTS: cut each window of that day into blocks of consultationMinutes,
    // then drop the blocks in the past and the blocks that overlap a booked appointment.
    // Example: window 09:00-11:00, 30 min, 10:00 booked -> 09:00, 09:30, 10:30
    public List<LocalDateTime> getFreeSlots(Long doctorId, LocalDate date) {
        Doctor doctor = getActiveDoctor(doctorId);
        int minutes = doctor.getConsultationMinutes();
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        LocalDateTime now = LocalDateTime.now();

        List<Appointment> booked =
                appointmentRepository.findBookedByDoctorBetween(doctor.getId(), dayStart, dayEnd);

        List<LocalDateTime> free = new ArrayList<>();
        for (AvailabilitySlot window : slotRepository.findByDoctorBetween(doctor.getId(), dayStart, dayEnd)) {
            LocalDateTime start = window.getStartTime();
            while (!start.plusMinutes(minutes).isAfter(window.getEndTime())) {   // block fits in the window
                LocalDateTime end = start.plusMinutes(minutes);
                if (start.isAfter(now) && !overlapsAny(booked, start, end)) {
                    free.add(start);
                }
                start = end;
            }
        }
        return free;
    }

    // BOOKING: the hard part. One transaction, in this order:
    //   1. lock the doctor row   2. check the rules   3. insert
    // Two patients clicking the same slot at the same moment: the second one waits at
    // step 1 until the first transaction commits, then sees the new appointment at
    // step 2 and gets "already booked". So exactly one booking wins.
    @Transactional
    public Appointment book(Long patientUserId, Long doctorId, LocalDateTime start) {
        if (start == null) {
            throw new ValidationException("Choose a time");
        }

        // 1. Lock (pessimistic write lock on the doctor's row)
        Doctor doctor = doctorId == null ? null : doctorRepository.findByIdForUpdate(doctorId);
        if (doctor == null || doctor.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new UnknownResourceException("Unknown doctor");
        }
        LocalDateTime end = start.plusMinutes(doctor.getConsultationMinutes());

        // 2. Rules
        if (!start.isAfter(LocalDateTime.now())) {
            throw new ValidationException("This time is in the past");
        }
        if (!isInsideAWindow(doctor, start, end)) {
            throw new ValidationException("The doctor is not available at this time");
        }
        if (appointmentRepository.existsOverlapping(doctor.getId(), start, end)) {
            throw new ConflictException("Sorry, this time was just booked. Choose another one");
        }
        // Lock the patient row too (always AFTER the doctor: same order everywhere, so no deadlock).
        // Two bookings of the same patient with two different doctors at the same moment:
        // the second waits here, then sees the first one in the check below.
        User patient = userRepository.findByIdForUpdate(patientUserId);
        if (patient == null || patient.getRole() != Role.PATIENT) {
            throw new ValidationException("Only a patient can book");
        }
        // NEW (5b): the patient must be free too, whatever the doctor
        if (appointmentRepository.existsOverlappingForPatient(patient.getId(), start, end)) {
            throw new ConflictException("You already have an appointment at this time");
        }

        // 3. Insert
        Appointment a = new Appointment();
        a.setDoctor(doctor);
        a.setPatient(patient);
        a.setStartTime(start);
        a.setEndTime(end);
        a.setStatus(AppointmentStatus.BOOKED);
        a.setCancellationCode(newCode());
        appointmentRepository.save(a);
        return a;
    }

    // ---------- NEW in 3e-3: lists and cancellation ----------

    public List<Appointment> getMyAppointments(Long patientUserId) {
        return appointmentRepository.findByPatient(patientUserId);
    }

    // The 48h rule: a patient may cancel only if the appointment starts
    // more than 48 hours from now. After that, only reception can cancel.
    @Transactional
    public void cancelByPatient(Long patientUserId, Long appointmentId) {
        // R6: a patient may cancel ONLY their own appointment ("not yours").
        // CHANGED (5c): checked first, before we say anything about its status.
        Appointment a = appointmentId == null ? null : appointmentRepository.findById(appointmentId);
        if (a != null && !a.getPatient().getId().equals(patientUserId)) {
            throw new AccessDeniedException("This appointment is not yours");
        }
        a = findBooked(appointmentId);
        if (!a.getStartTime().isAfter(LocalDateTime.now().plusHours(48))) {
            throw new ConflictException("Less than 48 hours before the appointment: please call reception");
        }
        a.setStatus(AppointmentStatus.CANCELLED);   // managed entity: saved at commit
    }

    // Reception can cancel any booked appointment, at any time
    @Transactional
    public void cancelByReception(Long appointmentId) {
        findBooked(appointmentId).setStatus(AppointmentStatus.CANCELLED);
    }

    public Appointment findByCode(String code) {
        if (code == null || code.isBlank()) {
            throw new ValidationException("Type a booking code");
        }
        Appointment a = appointmentRepository.findByCode(code.trim().toUpperCase());
        if (a == null) {
            throw new UnknownResourceException("No appointment with this code");
        }
        return a;
    }

    public List<Appointment> getUpcoming() {
        return appointmentRepository.findUpcomingBooked(LocalDateTime.now());
    }

    // Doctor: my booked appointments on one day
    public List<Appointment> getDoctorSchedule(Long doctorUserId, LocalDate date) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId);
        if (doctor == null) {
            throw new ValidationException("No doctor profile for this account");
        }
        return appointmentRepository.findBookedByDoctorBetween(
                doctor.getId(), date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    // NEW (3e-6) Doctor: all my upcoming booked appointments
    public List<Appointment> getDoctorUpcoming(Long doctorUserId) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId);
        if (doctor == null) {
            throw new ValidationException("No doctor profile for this account");
        }
        return appointmentRepository.findUpcomingBookedByDoctor(doctor.getId(), LocalDateTime.now());
    }

    private Appointment findBooked(Long appointmentId) {
        Appointment a = appointmentId == null ? null : appointmentRepository.findById(appointmentId);
        if (a == null) {
            throw new UnknownResourceException("Unknown appointment");
        }
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            throw new ConflictException("This appointment is already cancelled");
        }
        return a;
    }

    // ---------- NEW in 3e-4: reception books for a patient ----------

    public List<Doctor> getAllActiveDoctors() {
        return doctorRepository.findAllActive();
    }

    // The patient who phones must already have an account (every appointment belongs to one)
    public User findPatient(String username) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Type the patient's username");
        }
        User user = userRepository.findByUsername(username.trim());
        if (user == null || user.getRole() != Role.PATIENT || user.getStatus() != UserStatus.ACTIVE) {
            throw new UnknownResourceException("No active patient with this username");
        }
        return user;
    }

    // ---------- NEW in 5c: used by the REST API ----------
    // The role check is HERE, in the service (R6): nobody can reach the data without it.

    // A patient books for themselves. Reception books for the patient it names.
    @Transactional
    public Appointment bookAs(Long userId, Role role, String patientUsername,
                              Long doctorId, LocalDateTime start) {
        if (role == Role.PATIENT) {
            return book(userId, doctorId, start);
        }
        if (role == Role.RECEPTION) {
            return book(findPatient(patientUsername).getId(), doctorId, start);
        }
        throw new AccessDeniedException("Only a patient or the reception can book");
    }

    // A patient cancels their own appointment (48h rule). Reception cancels any.
    @Transactional
    public void cancelByCode(Long userId, Role role, String code) {
        if (role != Role.PATIENT && role != Role.RECEPTION) {
            throw new AccessDeniedException("Only a patient or the reception can cancel");
        }
        Long appointmentId = findByCode(code).getId();
        if (role == Role.PATIENT) {
            cancelByPatient(userId, appointmentId);
        } else {
            cancelByReception(appointmentId);
        }
    }

    // The daily schedule shows patients' names and phones: only this doctor, or reception.
    public List<Appointment> getScheduleAs(Long userId, Role role, Long doctorId, LocalDate date) {
        if (role != Role.DOCTOR && role != Role.RECEPTION) {
            throw new AccessDeniedException("The schedule is for the clinic staff");
        }
        Doctor doctor = doctorRepository.findById(doctorId);
        if (doctor == null) {
            throw new UnknownResourceException("Unknown doctor");
        }
        if (role == Role.DOCTOR && !doctor.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("This schedule is not yours");
        }
        return appointmentRepository.findBookedByDoctorBetween(
                doctorId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    // The block must be inside a window AND start on the window's grid
    // (09:00, 09:30, ... not 09:10), so nobody can send a made-up time.
    private boolean isInsideAWindow(Doctor doctor, LocalDateTime start, LocalDateTime end) {
        for (AvailabilitySlot w : slotRepository.findByDoctorBetween(doctor.getId(), start, end)) {
            boolean inside = !start.isBefore(w.getStartTime()) && !end.isAfter(w.getEndTime());
            // CHANGED (5c): seconds, not minutes. toMinutes() cuts the seconds off, so 09:30:30 was accepted.
            long fromWindowStart = Duration.between(w.getStartTime(), start).toSeconds();
            if (inside && start.getNano() == 0
                    && fromWindowStart % (doctor.getConsultationMinutes() * 60L) == 0) {
                return true;
            }
        }
        return false;
    }

    private boolean overlapsAny(List<Appointment> booked, LocalDateTime start, LocalDateTime end) {
        for (Appointment a : booked) {
            if (a.getStartTime().isBefore(end) && a.getEndTime().isAfter(start)) {
                return true;
            }
        }
        return false;
    }

    // 8 characters, e.g. "3F9A1C07"
    private String newCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
