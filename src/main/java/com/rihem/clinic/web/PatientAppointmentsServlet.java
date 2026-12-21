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
import java.time.LocalDateTime;

// Patient: my appointments + cancel (48h rule checked in the service)
@WebServlet("/patient/appointments")
public class PatientAppointmentsServlet extends HttpServlet {

    @Inject
    private AppointmentService appointmentService;

    @Inject
    private CurrentUser currentUser;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("appointments", appointmentService.getMyAppointments(currentUser.getId()));
        // Only to decide if the JSP shows the Cancel button; the service checks again
        req.setAttribute("cancelLimit", LocalDateTime.now().plusHours(48));
        req.setAttribute("now", LocalDateTime.now());
        req.getRequestDispatcher("/WEB-INF/views/patient-appointments.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            appointmentService.cancelByPatient(currentUser.getId(),
                    Long.valueOf(req.getParameter("appointmentId")));
            resp.sendRedirect(req.getContextPath() + "/patient/appointments?cancelled=1");   // PRG
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Unknown appointment");
            doGet(req, resp);
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }
}
