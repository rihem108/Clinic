package com.rihem.clinic.web;

import static com.rihem.clinic.TestUtil.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.rihem.clinic.model.*;
import com.rihem.clinic.service.*;
import jakarta.ws.rs.core.MediaType;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.jboss.resteasy.mock.MockDispatcherFactory;
import org.jboss.resteasy.mock.MockHttpRequest;
import org.jboss.resteasy.mock.MockHttpResponse;
import org.jboss.resteasy.spi.Dispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// REST test: URL -> resource -> status code + JSON. It uses RESTEasy, the JAX-RS
// of WildFly, without starting a server. The service is a mock.
// The filters (401, CSRF) are not here: docs/api.http tests them on the real server.
class RestApiTest {

    private final AppointmentService service = mock(AppointmentService.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final LocalDateTime start = LocalDateTime.of(2030, 1, 15, 9, 30);
    private Dispatcher dispatcher;
    private Doctor doctor;

    @BeforeEach
    void setUp() {
        DoctorResource doctors = new DoctorResource();
        set(doctors, "appointmentService", service);
        set(doctors, "currentUser", currentUser);
        AppointmentResource appointments = new AppointmentResource();
        set(appointments, "appointmentService", service);
        set(appointments, "currentUser", currentUser);

        dispatcher = MockDispatcherFactory.createDispatcher();
        dispatcher.getRegistry().addSingletonResource(doctors);
        dispatcher.getRegistry().addSingletonResource(appointments);
        dispatcher.getProviderFactory().registerProvider(ApiExceptionMapper.class);

        when(currentUser.getId()).thenReturn(20L);
        when(currentUser.getRole()).thenReturn(Role.PATIENT);

        Specialty cardiology = new Specialty();
        cardiology.setName("Cardiology");
        doctor = doctor(user("omar", Role.DOCTOR), cardiology, 30);
        doctor.getUser().setPasswordHash("SECRET-HASH");
        set(doctor, "id", 1L);
    }

    private MockHttpResponse send(MockHttpRequest request) {
        MockHttpResponse response = new MockHttpResponse();
        dispatcher.invoke(request, response);
        return response;
    }

    private MockHttpResponse get(String url) throws Exception {
        return send(MockHttpRequest.get(url));
    }

    private MockHttpResponse post(String json) throws Exception {
        return send(MockHttpRequest.post("/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void doctorsReturn200AndNeverThePasswordHash() throws Exception {
        when(service.getAllActiveDoctors()).thenReturn(List.of(doctor));

        MockHttpResponse r = get("/doctors");

        assertEquals(200, r.getStatus());
        assertTrue(r.getContentAsString().contains("\"specialty\":\"Cardiology\""));
        assertFalse(r.getContentAsString().contains("SECRET-HASH"));
    }

    @Test
    void slotsReturnStartAndEnd() throws Exception {
        when(service.getActiveDoctor(1L)).thenReturn(doctor);
        when(service.getFreeSlots(1L, LocalDate.of(2030, 1, 15))).thenReturn(List.of(start));

        MockHttpResponse r = get("/doctors/1/slots?date=2030-01-15");

        assertEquals(200, r.getStatus());
        assertTrue(r.getContentAsString().contains("\"startTime\":\"2030-01-15T09:30:00\""));
        assertTrue(r.getContentAsString().contains("\"endTime\":\"2030-01-15T10:00:00\""));
    }

    @Test
    void aMissingOrWrongDateGives400() throws Exception {
        assertEquals(400, get("/doctors/1/slots").getStatus());
        assertEquals(400, get("/doctors/1/slots?date=hello").getStatus());
    }

    @Test
    void bookingGives201AndTheCode() throws Exception {
        Appointment a = new Appointment();
        a.setDoctor(doctor);
        a.setPatient(user("sami", Role.PATIENT));
        a.setStartTime(start);
        a.setEndTime(start.plusMinutes(30));
        a.setStatus(AppointmentStatus.BOOKED);
        a.setCancellationCode("3F9A1C07");
        when(service.bookAs(20L, Role.PATIENT, null, 1L, start)).thenReturn(a);

        MockHttpResponse r = post("{\"doctorId\":1,\"startTime\":\"2030-01-15T09:30\"}");

        assertEquals(201, r.getStatus());
        assertTrue(r.getContentAsString().contains("\"code\":\"3F9A1C07\""));
    }

    @Test
    void aTakenTimeGives409WithAJsonMessage() throws Exception {
        when(service.bookAs(any(), any(), any(), any(), any())).thenThrow(new ConflictException("Taken"));

        MockHttpResponse r = post("{\"doctorId\":1,\"startTime\":\"2030-01-15T09:30\"}");

        assertEquals(409, r.getStatus());
        assertTrue(r.getContentAsString().contains("\"message\":\"Taken\""));
    }

    @Test
    void badBodiesGive400() throws Exception {
        assertEquals(400, post("{}").getStatus());
        assertEquals(400, post("{\"doctorId\":1,\"startTime\":\"tomorrow\"}").getStatus());
        assertEquals(400, post("{\"doctorId\": ").getStatus());
    }

    @Test
    void cancelGives204Or403Or404() throws Exception {
        assertEquals(204, send(MockHttpRequest.delete("/appointments/AAAA1111")).getStatus());

        doThrow(new AccessDeniedException("Not yours")).when(service).cancelByCode(20L, Role.PATIENT, "BBBB2222");
        assertEquals(403, send(MockHttpRequest.delete("/appointments/BBBB2222")).getStatus());

        doThrow(new UnknownResourceException("Unknown")).when(service).cancelByCode(20L, Role.PATIENT, "CCCC3333");
        assertEquals(404, send(MockHttpRequest.delete("/appointments/CCCC3333")).getStatus());
    }

    @Test
    void anUnexpectedErrorGives500WithoutDetails() throws Exception {
        when(service.getAllActiveDoctors()).thenThrow(new IllegalStateException("secret detail"));

        MockHttpResponse r = get("/doctors");

        assertEquals(500, r.getStatus());
        assertFalse(r.getContentAsString().contains("secret detail"));
    }
}
