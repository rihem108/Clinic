package com.rihem.clinic.service;

import static com.rihem.clinic.TestUtil.*;
import static org.junit.jupiter.api.Assertions.*;

import com.rihem.clinic.model.*;
import com.rihem.clinic.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;

// THE HARD PART: two threads book at the same moment. Exactly one must win.
// Real AppointmentService + real repositories + H2. Without the lock
// (findByIdForUpdate) both threads pass the overlap check, and this test fails.
class ConcurrentBookingTest {

    private static EntityManagerFactory emf;
    private static Long omarId, chirazId, samiId, monaId;
    private static final LocalDate DAY = LocalDate.now().plusDays(5);

    @BeforeAll
    static void insertData() {
        emf = Persistence.createEntityManagerFactory("clinicTestPU");
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Specialty specialty = new Specialty();
        specialty.setName("Cardiology");
        em.persist(specialty);
        omarId = newDoctor(em, "omar", specialty);
        chirazId = newDoctor(em, "chiraz", specialty);
        User sami = user("sami", Role.PATIENT);
        User mona = user("mona", Role.PATIENT);
        em.persist(sami);
        em.persist(mona);
        em.getTransaction().commit();
        samiId = sami.getId();
        monaId = mona.getId();
        em.close();
    }

    private static Long newDoctor(EntityManager em, String name, Specialty specialty) {
        User u = user(name, Role.DOCTOR);
        em.persist(u);
        Doctor d = doctor(u, specialty, 30);
        em.persist(d);
        AvailabilitySlot window = new AvailabilitySlot();
        window.setDoctor(d);
        window.setStartTime(DAY.atTime(8, 0));
        window.setEndTime(DAY.atTime(18, 0));
        em.persist(window);
        return d.getId();
    }

    @AfterAll
    static void closeDatabase() {
        emf.close();
    }

    // Repeated on 10 different times, because a race does not show up every time
    @RepeatedTest(10)
    void twoPatientsSameDoctorSameTime(RepetitionInfo info) throws Exception {
        LocalDateTime start = DAY.atTime(8, 0).plusMinutes(30L * info.getCurrentRepetition());
        assertExactlyOneWins(
                () -> bookInOneTransaction(samiId, omarId, start),
                () -> bookInOneTransaction(monaId, omarId, start));
    }

    @RepeatedTest(10)
    void samePatientTwoDoctorsSameTime(RepetitionInfo info) throws Exception {
        LocalDateTime start = DAY.atTime(12, 30).plusMinutes(30L * info.getCurrentRepetition());
        assertExactlyOneWins(
                () -> bookInOneTransaction(samiId, omarId, start),
                () -> bookInOneTransaction(samiId, chirazId, start));
    }

    private void assertExactlyOneWins(Callable<String> first, Callable<String> second) throws Exception {
        ExecutorService threads = Executors.newFixedThreadPool(2);
        CyclicBarrier startTogether = new CyclicBarrier(2);
        try {
            Future<String> a = threads.submit(() -> { startTogether.await(); return first.call(); });
            Future<String> b = threads.submit(() -> { startTogether.await(); return second.call(); });
            List<String> results = List.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS))
                    .stream().sorted().toList();
            assertEquals(List.of("BOOKED", "CONFLICT"), results);
        } finally {
            threads.shutdownNow();
        }
    }

    // What WildFly does for each request: its own EntityManager and its own transaction (@Transactional)
    private static String bookInOneTransaction(Long patientId, Long doctorId, LocalDateTime start) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            newService(em).book(patientId, doctorId, start);
            em.getTransaction().commit();
            return "BOOKED";
        } catch (ConflictException e) {
            em.getTransaction().rollback();
            return "CONFLICT";
        } finally {
            em.close();
        }
    }

    // What @Inject does in WildFly
    private static AppointmentService newService(EntityManager em) {
        AppointmentService service = new AppointmentService();
        set(service, "appointmentRepository", withEm(new AppointmentRepository(), em));
        set(service, "slotRepository", withEm(new AvailabilitySlotRepository(), em));
        set(service, "doctorRepository", withEm(new DoctorRepository(), em));
        set(service, "userRepository", withEm(new UserRepository(), em));
        return service;
    }

    private static Object withEm(Object repository, EntityManager em) {
        set(repository, "em", em);
        return repository;
    }
}
