package com.rihem.clinic.web;

import com.rihem.clinic.service.AvailabilityService;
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
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

// Doctor: list my availability windows, add one, remove one.
// Under /doctor/ -> the filter lets only DOCTOR in.
@WebServlet("/doctor/availability")
public class DoctorAvailabilityServlet extends HttpServlet {

    @Inject
    private AvailabilityService availabilityService;

    @Inject
    private CurrentUser currentUser;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("slots", availabilityService.getMySlots(currentUser.getId()));
        req.getRequestDispatcher("/WEB-INF/views/doctor-availability.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            if ("remove".equals(req.getParameter("action"))) {
                availabilityService.remove(currentUser.getId(), Long.valueOf(req.getParameter("slotId")));
            } else {
                // HTTP translation only: text from the form -> Java date/time
                availabilityService.add(currentUser.getId(),
                        LocalDate.parse(req.getParameter("date")),    // "2026-12-24"
                        LocalTime.parse(req.getParameter("from")),    // "09:00"
                        LocalTime.parse(req.getParameter("to")));     // "12:00"
            }
            resp.sendRedirect(req.getContextPath() + "/doctor/availability");   // PRG
        } catch (DateTimeParseException | NumberFormatException e) {
            req.setAttribute("error", "Please fill the date and both times");
            doGet(req, resp);
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("fieldErrors", e.getFieldErrors());   // R7: messages under each field
            doGet(req, resp);
        }
    }
}
