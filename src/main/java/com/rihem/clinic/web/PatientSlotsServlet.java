package com.rihem.clinic.web;

import com.rihem.clinic.model.Appointment;
import com.rihem.clinic.service.AppointmentService;
import com.rihem.clinic.service.CurrentUser;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

// Patient: free slots of one doctor on one day (GET) and book one (POST).
// URL example: /patient/slots?doctorId=5&date=2026-12-22
@WebServlet("/patient/slots")
public class PatientSlotsServlet extends HttpServlet {

    @Inject
    private AppointmentService appointmentService;

    @Inject
    private CurrentUser currentUser;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Long doctorId = Long.valueOf(req.getParameter("doctorId"));
            String d = req.getParameter("date");
            LocalDate date = (d == null || d.isBlank()) ? LocalDate.now().plusDays(1) : LocalDate.parse(d);

            req.setAttribute("doctor", appointmentService.getActiveDoctor(doctorId));
            req.setAttribute("date", date);
            req.setAttribute("slots", appointmentService.getFreeSlots(doctorId, date));
        } catch (NumberFormatException | DateTimeParseException e) {
            req.setAttribute("error", "Choose a doctor and a valid date");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/patient-slots.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String doctorId = req.getParameter("doctorId");
        String date = req.getParameter("date");
        try {
            Appointment a = appointmentService.book(
                    currentUser.getId(),
                    Long.valueOf(doctorId),
                    LocalDateTime.parse(req.getParameter("start")));   // "2026-12-22T09:30"

            // PRG: show the same page again with the booking code
            resp.sendRedirect(req.getContextPath() + "/patient/slots?doctorId=" + doctorId
                    + "&date=" + date + "&code=" + a.getCancellationCode());
        } catch (NumberFormatException | DateTimeParseException e) {
            req.setAttribute("bookError", "Choose a time");
            doGet(req, resp);
        } catch (ValidationException e) {
            req.setAttribute("bookError", e.getMessage());
            doGet(req, resp);
        }
    }
}
