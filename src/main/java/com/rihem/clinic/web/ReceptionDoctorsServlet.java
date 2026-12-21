package com.rihem.clinic.web;

import com.rihem.clinic.service.DoctorService;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Reception: list of doctors waiting, with Approve / Reject buttons.
// Under /reception/ -> the filter lets only RECEPTION in.
@WebServlet("/reception/doctors")
public class ReceptionDoctorsServlet extends HttpServlet {

    @Inject
    private DoctorService doctorService;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("pending", doctorService.getPending());
        req.getRequestDispatcher("/WEB-INF/views/reception-doctors.jsp").forward(req, resp);
    }

    // Changes data -> POST, then redirect (Post/Redirect/Get)
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            Long doctorId = Long.valueOf(req.getParameter("doctorId"));
            if ("approve".equals(action)) {
                doctorService.approve(doctorId);
            } else if ("reject".equals(action)) {
                doctorService.reject(doctorId);
            }
            resp.sendRedirect(req.getContextPath() + "/reception/doctors?done=" + action);
        } catch (NumberFormatException | ValidationException e) {
            req.setAttribute("error", e instanceof ValidationException ? e.getMessage() : "Unknown doctor");
            doGet(req, resp);
        }
    }
}
