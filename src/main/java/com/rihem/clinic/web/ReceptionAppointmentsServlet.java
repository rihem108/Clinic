package com.rihem.clinic.web;

import com.rihem.clinic.service.AppointmentService;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Reception: search by booking code, see all upcoming appointments, cancel any (no 48h rule)
@WebServlet("/reception/appointments")
public class ReceptionAppointmentsServlet extends HttpServlet {

    @Inject
    private AppointmentService appointmentService;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String code = req.getParameter("code");
        if (code != null) {
            try {
                req.setAttribute("found", appointmentService.findByCode(code));
            } catch (ValidationException e) {
                req.setAttribute("searchError", e.getMessage());
            }
        }
        req.setAttribute("upcoming", appointmentService.getUpcoming());
        req.getRequestDispatcher("/WEB-INF/views/reception-appointments.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            appointmentService.cancelByReception(Long.valueOf(req.getParameter("appointmentId")));
            resp.sendRedirect(req.getContextPath() + "/reception/appointments?cancelled=1");   // PRG
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Unknown appointment");
            doGet(req, resp);
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }
}
