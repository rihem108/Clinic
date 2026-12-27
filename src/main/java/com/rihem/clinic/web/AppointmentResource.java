package com.rihem.clinic.web;

import com.rihem.clinic.dto.AppointmentDTO;
import com.rihem.clinic.dto.AppointmentRequest;
import com.rihem.clinic.model.Appointment;
import com.rihem.clinic.service.AppointmentService;
import com.rihem.clinic.service.CurrentUser;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

// Book and cancel. No try/catch for the business rules here:
// the service throws, ApiExceptionMapper turns the exception into a status code.
@Path("/appointments")
@Produces(MediaType.APPLICATION_JSON)
public class AppointmentResource {

    @Inject
    private AppointmentService appointmentService;

    @Inject
    private CurrentUser currentUser;

    // POST /api/appointments -> 201 Created + the appointment with its code
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(AppointmentRequest request) {
        if (request == null || request.getDoctorId() == null || request.getStartTime() == null) {
            throw new ValidationException("doctorId and startTime are required");
        }
        LocalDateTime start;
        try {
            start = LocalDateTime.parse(request.getStartTime());
        } catch (DateTimeParseException e) {
            throw new ValidationException("Wrong startTime, expected e.g. 2026-12-28T09:30");
        }
        Appointment a = appointmentService.bookAs(currentUser.getId(), currentUser.getRole(),
                request.getPatientUsername(), request.getDoctorId(), start);
        return Response.status(Response.Status.CREATED).entity(new AppointmentDTO(a)).build();
    }

    // DELETE /api/appointments/3F9A1C07 -> 204 No Content ("done, nothing to return")
    @DELETE
    @Path("/{code}")
    public Response cancel(@PathParam("code") String code) {
        appointmentService.cancelByCode(currentUser.getId(), currentUser.getRole(), code);
        return Response.noContent().build();
    }
}
