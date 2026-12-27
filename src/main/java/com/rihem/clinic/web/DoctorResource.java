package com.rihem.clinic.web;

import com.rihem.clinic.dto.DoctorDTO;
import com.rihem.clinic.dto.ScheduleEntryDTO;
import com.rihem.clinic.dto.SlotDTO;
import com.rihem.clinic.model.Appointment;
import com.rihem.clinic.model.Doctor;
import com.rihem.clinic.service.AppointmentService;
import com.rihem.clinic.service.CurrentUser;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Same pattern as ProductResource (Lab 5, Step 2). HTTP translation only:
// the rules stay in AppointmentService, the same service the JSP pages use.
@Path("/doctors")
@Produces(MediaType.APPLICATION_JSON)
public class DoctorResource {

    @Inject
    private AppointmentService appointmentService;

    @Inject
    private CurrentUser currentUser;

    // GET /api/doctors : public, approved doctors only
    @GET
    public List<DoctorDTO> getAll() {
        List<DoctorDTO> result = new ArrayList<>();
        for (Doctor d : appointmentService.getAllActiveDoctors()) {
            result.add(new DoctorDTO(d));
        }
        return result;
    }

    // GET /api/doctors/5/slots?date=2026-12-28 : any logged-in user
    @GET
    @Path("/{id}/slots")
    public List<SlotDTO> getSlots(@PathParam("id") Long id, @QueryParam("date") String date) {
        LocalDate day = parseDate(date);
        int minutes = appointmentService.getActiveDoctor(id).getConsultationMinutes();
        List<SlotDTO> result = new ArrayList<>();
        for (LocalDateTime start : appointmentService.getFreeSlots(id, day)) {
            result.add(new SlotDTO(start, start.plusMinutes(minutes)));
        }
        return result;
    }

    // GET /api/doctors/5/schedule?date=2026-12-28 : this doctor, or reception
    @GET
    @Path("/{id}/schedule")
    public List<ScheduleEntryDTO> getSchedule(@PathParam("id") Long id, @QueryParam("date") String date) {
        List<ScheduleEntryDTO> result = new ArrayList<>();
        for (Appointment a : appointmentService.getScheduleAs(
                currentUser.getId(), currentUser.getRole(), id, parseDate(date))) {
            result.add(new ScheduleEntryDTO(a));
        }
        return result;
    }

    private LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            throw new ValidationException("The date parameter is required, e.g. ?date=2026-12-28");
        }
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Wrong date, expected e.g. 2026-12-28");
        }
    }
}
