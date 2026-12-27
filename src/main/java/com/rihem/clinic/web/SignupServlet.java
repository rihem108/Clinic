package com.rihem.clinic.web;

import com.rihem.clinic.model.User;
import com.rihem.clinic.service.CurrentUser;
import com.rihem.clinic.service.DoctorService;
import com.rihem.clinic.service.PatientService;
import com.rihem.clinic.service.SpecialtyService;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// ONE "Create account" page for everybody. The visitor must choose a role.
// Replaces DoctorSignupServlet (/doctor/signup).
@WebServlet("/signup")
public class SignupServlet extends HttpServlet {

    @Inject
    private PatientService patientService;

    @Inject
    private DoctorService doctorService;

    @Inject
    private SpecialtyService specialtyService;

    @Inject
    private CurrentUser currentUser;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("specialties", specialtyService.getAll());
        req.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = req.getParameter("role");
        try {
            if ("PATIENT".equals(role)) {
                User user = patientService.register(
                        req.getParameter("username"),
                        req.getParameter("password"),
                        req.getParameter("fullName"),
                        req.getParameter("phone"));

                // The patient enters directly: log them in now
                req.getSession();
                req.changeSessionId();   // same as in LoginServlet (R6)
                currentUser.login(user);
                resp.sendRedirect(req.getContextPath() + currentUser.getHomePath());

            } else if ("DOCTOR".equals(role)) {
                doctorService.signUp(
                        req.getParameter("username"),
                        req.getParameter("password"),
                        req.getParameter("fullName"),
                        req.getParameter("phone"),
                        parseLong(req.getParameter("specialtyId")),
                        req.getParameter("newSpecialty"),
                        parseInt(req.getParameter("consultationMinutes")));

                // The doctor is PENDING: wait for reception, so back to sign in
                resp.sendRedirect(req.getContextPath() + "/login?registered=doctor");

            } else {
                throw new ValidationException("Choose who you are: patient or doctor");
            }
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("fieldErrors", e.getFieldErrors());   // R7: messages under each field
            doGet(req, resp);
        }
    }

    private Long parseLong(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return Long.valueOf(s);
        } catch (NumberFormatException e) {
            throw new ValidationException("Unknown specialty");
        }
    }

    private int parseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new ValidationException("Consultation length must be a number of minutes");
        }
    }
}
