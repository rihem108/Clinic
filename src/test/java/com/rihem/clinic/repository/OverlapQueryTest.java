package com.rihem.clinic.repository;

import static com.rihem.clinic.TestUtil.*;
import static org.junit.jupiter.api.Assertions.*;

import com.rihem.clinic.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// INTEGRATION test: the real JPQL overlap query on a real H2 database.
// One appointment exists: 09:30-10:00. The boundaries are the hard part (p. 6).
class OverlapQueryTest {

    private static EntityManagerFactory emf;
    private EntityManager em;
    private AppointmentRepository repository;
    private Doctor doctor;
    private User patient;
    private Appointment existing;
    private final LocalDate day = LocalDate.of(2030, 1, 15);

    @BeforeAll
    static void openDatabase() {
        emf = Persistence.createEntityManagerFactory("clinicTestPU");
    }

    @AfterAll
    static void closeDatabase() {
        emf.close();
    }

    @BeforeEach
    void insertOneAppointment() {
        em = emf.createEntityManager();
        repository = new AppointmentRepository();
        set(repository, "em", em);

        em.getTransaction().begin();   // never committed: rolled back after each test
        Specialty specialty = new Specialty();
        specialty.setName("Cardiology");
        em.persist(specialty);
        User doctorUser = user("omar", Role.DOCTOR);
        em.persist(doctorUser);
        patient = user("sami", Role.PATIENT);
        em.persist(patient);
        doctor = doctor(doctorUser, specialty, 30);
        em.persist(doctor);

        existing = new Appointment();
        existing.setDoctor(doctor);
        existing.setPatient(patient);
        existing.setStartTime(day.atTime(9, 30));
        existing.setEndTime(day.atTime(10, 0));
        existing.setCancellationCode("AAAA1111");
        existing.setStatus(AppointmentStatus.BOOKED);
        repository.save(existing);
        em.flush();
    }

    @AfterEach
    void undo() {
        em.getTransaction().rollback();
        em.close();
    }

    @ParameterizedTest(name = "{0}-{1} overlaps 09:30-10:00: {2}")
    @CsvSource({
            "09:00, 09:30, false",   // ends exactly when it starts
            "10:00, 10:30, false",   // starts exactly when it ends
            "09:30, 10:00, true",    // the same time
            "09:00, 10:00, true",    // covers the start (example of p. 6)
            "09:45, 10:15, true",    // covers the end
            "09:00, 11:00, true",    // contains it
            "09:40, 09:50, true",    // inside it
            "09:00, 09:31, true",    // one minute too much
            "09:59, 10:30, true"
    })
    void overlapBoundaries(LocalTime start, LocalTime end, boolean expected) {
        assertEquals(expected,
                repository.existsOverlapping(doctor.getId(), day.atTime(start), day.atTime(end)));
        assertEquals(expected,
                repository.existsOverlappingForPatient(patient.getId(), day.atTime(start), day.atTime(end)));
    }

    @Test
    void aCancelledAppointmentFreesTheTime() {
        existing.setStatus(AppointmentStatus.CANCELLED);
        assertFalse(repository.existsOverlapping(doctor.getId(), day.atTime(9, 30), day.atTime(10, 0)));
    }

    @Test
    void anotherDoctorIsNotConcerned() {
        assertFalse(repository.existsOverlapping(-1L, day.atTime(9, 30), day.atTime(10, 0)));
    }

    @Test
    void findByCodeReturnsTheAppointmentOrNull() {
        assertEquals(existing, repository.findByCode("AAAA1111"));
        assertNull(repository.findByCode("ZZZZ9999"));
    }
}
