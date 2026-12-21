package com.rihem.clinic.web;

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
import java.time.format.DateTimeParseException;

// Doctor: my booked appointments.
//   /doctor/schedule              -> all upcoming appointments
//   /doctor/schedule?date=2026-12-22 -> only that day
@WebServlet("/doctor/schedule")
public class DoctorScheduleServlet extends HttpServlet {

    @Inject
    private AppointmentService appointmentService;

    @Inject
    private CurrentUser currentUser;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String d = req.getParameter("date");
            if (d == null || d.isBlank()) {
                req.setAttribute("appointments", appointmentService.getDoctorUpcoming(currentUser.getId()));
            } else {
                LocalDate date = LocalDate.parse(d);
                req.setAttribute("date", date);
                req.setAttribute("appointments", appointmentService.getDoctorSchedule(currentUser.getId(), date));
            }
        } catch (DateTimeParseException e) {
            req.setAttribute("error", "Choose a valid date");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/doctor-schedule.jsp").forward(req, resp);
    }
}
