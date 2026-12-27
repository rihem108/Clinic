package com.rihem.clinic.service;

import static com.rihem.clinic.TestUtil.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import com.rihem.clinic.model.*;
import com.rihem.clinic.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

// UNIT test: the booking rules alone. No database: Mockito plays the repositories.
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AppointmentServiceTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private AvailabilitySlotRepository slotRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private AppointmentService service;

    // In 5 days, 09:00-11:00, consultations of 30 minutes
    private final LocalDate day = LocalDate.now().plusDays(5);
    private Doctor doctor;
    private User patient;

    @BeforeEach
    void setUp() {
        User doctorUser = user("omar", Role.DOCTOR);
        set(doctorUser, "id", 10L);
        doctor = doctor(doctorUser, new Specialty(), 30);
        set(doctor, "id", 1L);
        patient = user("sami", Role.PATIENT);
        set(patient, "id", 20L);

        AvailabilitySlot window = new AvailabilitySlot();
        window.setDoctor(doctor);
        window.setStartTime(day.atTime(9, 0));
        window.setEndTime(day.atTime(11, 0));

        when(doctorRepository.findById(1L)).thenReturn(doctor);
        when(doctorRepository.findByIdForUpdate(1L)).thenReturn(doctor);
        when(userRepository.findByIdForUpdate(20L)).thenReturn(patient);
        when(slotRepository.findByDoctorBetween(anyLong(), any(), any())).thenReturn(List.of(window));
    }

    private Appointment appointment(LocalDateTime start) {
        Appointment a = new Appointment();
        set(a, "id", 5L);
        a.setDoctor(doctor);
        a.setPatient(patient);
        a.setStartTime(start);
        a.setEndTime(start.plusMinutes(30));
        a.setStatus(AppointmentStatus.BOOKED);
        when(appointmentRepository.findById(5L)).thenReturn(a);
        return a;
    }

    // ---------- booking ----------

    @Test
    void bookSavesTheAppointmentWithItsEndAndACode() {
        Appointment a = service.book(20L, 1L, day.atTime(9, 30));

        assertEquals(day.atTime(10, 0), a.getEndTime());
        assertEquals(AppointmentStatus.BOOKED, a.getStatus());
        assertEquals(8, a.getCancellationCode().length());
        verify(appointmentRepository).save(a);
    }

    @Test
    void bookLocksTheDoctorBeforeCheckingTheOverlap() {
        service.book(20L, 1L, day.atTime(9, 30));

        InOrder order = inOrder(doctorRepository, appointmentRepository);
        order.verify(doctorRepository).findByIdForUpdate(1L);
        order.verify(appointmentRepository).existsOverlapping(1L, day.atTime(9, 30), day.atTime(10, 0));
        order.verify(appointmentRepository).save(any());
    }

    @Test
    void bookRefusesATakenTime() {
        when(appointmentRepository.existsOverlapping(anyLong(), any(), any())).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.book(20L, 1L, day.atTime(9, 30)));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void bookRefusesAPatientWhoIsAlreadyBusy() {
        when(appointmentRepository.existsOverlappingForPatient(anyLong(), any(), any())).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.book(20L, 1L, day.atTime(9, 30)));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void bookRefusesBadTimes() {
        assertThrows(ValidationException.class, () -> service.book(20L, 1L, null));
        assertThrows(ValidationException.class, () -> service.book(20L, 1L, LocalDateTime.now().minusDays(1)));
        assertThrows(ValidationException.class, () -> service.book(20L, 1L, day.atTime(9, 10)));      // not on the grid
        assertThrows(ValidationException.class, () -> service.book(20L, 1L, day.atTime(9, 30, 30)));  // seconds
        assertThrows(ValidationException.class, () -> service.book(20L, 1L, day.atTime(11, 0)));      // after the window
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void bookRefusesAnUnknownOrPendingDoctor() {
        assertThrows(UnknownResourceException.class, () -> service.book(20L, 99L, day.atTime(9, 30)));

        doctor.getUser().setStatus(UserStatus.PENDING);
        assertThrows(UnknownResourceException.class, () -> service.book(20L, 1L, day.atTime(9, 30)));
    }

    @Test
    void aDoctorCannotBook() {
        assertThrows(AccessDeniedException.class,
                () -> service.bookAs(10L, Role.DOCTOR, null, 1L, day.atTime(9, 30)));
    }

    // ---------- free slots ----------

    @Test
    void freeSlotsSkipTheBookedOneAndKeepItsNeighbours() {
        Appointment booked = appointment(day.atTime(9, 30));
        when(appointmentRepository.findBookedByDoctorBetween(anyLong(), any(), any()))
                .thenReturn(List.of(booked));

        assertEquals(List.of(day.atTime(9, 0), day.atTime(10, 0), day.atTime(10, 30)),
                service.getFreeSlots(1L, day));
    }

    // ---------- cancellation ----------

    @Test
    void patientCancelsMoreThan48HoursBefore() {
        Appointment a = appointment(LocalDateTime.now().plusHours(49));
        service.cancelByPatient(20L, 5L);
        assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
    }

    @Test
    void patientCannotCancelLessThan48HoursBeforeButReceptionCan() {
        Appointment a = appointment(LocalDateTime.now().plusHours(47));

        assertThrows(ConflictException.class, () -> service.cancelByPatient(20L, 5L));
        assertEquals(AppointmentStatus.BOOKED, a.getStatus());

        service.cancelByReception(5L);
        assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
    }

    @Test
    void patientCannotCancelAnotherPatientsAppointment() {
        Appointment a = appointment(LocalDateTime.now().plusDays(5));
        assertThrows(AccessDeniedException.class, () -> service.cancelByPatient(21L, 5L));
        assertEquals(AppointmentStatus.BOOKED, a.getStatus());
    }

    @Test
    void cannotCancelTwice() {
        appointment(LocalDateTime.now().plusDays(5));
        service.cancelByPatient(20L, 5L);
        assertThrows(ConflictException.class, () -> service.cancelByPatient(20L, 5L));
    }

    // ---------- schedule ----------

    @Test
    void onlyThisDoctorOrReceptionSeesTheSchedule() {
        assertDoesNotThrow(() -> service.getScheduleAs(10L, Role.DOCTOR, 1L, day));
        assertDoesNotThrow(() -> service.getScheduleAs(30L, Role.RECEPTION, 1L, day));
        assertThrows(AccessDeniedException.class, () -> service.getScheduleAs(11L, Role.DOCTOR, 1L, day));
        assertThrows(AccessDeniedException.class, () -> service.getScheduleAs(20L, Role.PATIENT, 1L, day));
    }
}
