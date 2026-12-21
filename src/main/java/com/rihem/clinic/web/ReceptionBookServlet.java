package com.rihem.clinic.web;

import com.rihem.clinic.model.Appointment;
import com.rihem.clinic.model.User;
import com.rihem.clinic.service.AppointmentService;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

// Reception books for a patient who phones or walks in.
// Same AppointmentService.book(...) as the patient: same lock, same rules.
// URL example: /reception/book?patient=sami&doctorId=5&date=2026-12-22
@WebServlet("/reception/book")
public class ReceptionBookServlet extends HttpServlet {

    @Inject
    private AppointmentService appointmentService;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("doctors", appointmentService.getAllActiveDoctors());

        String d = req.getParameter("date");
        String doctorId = req.getParameter("doctorId");
        try {
            LocalDate date = (d == null || d.isBlank()) ? LocalDate.now().plusDays(1) : LocalDate.parse(d);
            req.setAttribute("date", date);

            // Show free times only when the patient and the doctor are chosen
            if (req.getParameter("patient") != null && doctorId != null && !doctorId.isBlank()) {
                User patient = appointmentService.findPatient(req.getParameter("patient"));
                req.setAttribute("patientUser", patient);
                req.setAttribute("slots", appointmentService.getFreeSlots(Long.valueOf(doctorId), date));
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            req.setAttribute("error", "Choose a doctor and a valid date");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/reception-book.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            User patient = appointmentService.findPatient(req.getParameter("patient"));
            Appointment a = appointmentService.book(
                    patient.getId(),
                    Long.valueOf(req.getParameter("doctorId")),
                    LocalDateTime.parse(req.getParameter("start")));

            // PRG: back to the same page with the code to read to the patient
            resp.sendRedirect(req.getContextPath() + "/reception/book"
                    + "?patient=" + URLEncoder.encode(patient.getUsername(), StandardCharsets.UTF_8)
                    + "&doctorId=" + req.getParameter("doctorId")
                    + "&date=" + req.getParameter("date")
                    + "&code=" + a.getCancellationCode());
        } catch (NumberFormatException | DateTimeParseException e) {
            req.setAttribute("bookError", "Choose a time");
            doGet(req, resp);
        } catch (ValidationException e) {
            req.setAttribute("bookError", e.getMessage());
            doGet(req, resp);
        }
    }
}
