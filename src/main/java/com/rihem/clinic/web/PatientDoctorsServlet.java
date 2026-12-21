package com.rihem.clinic.web;

import com.rihem.clinic.service.DoctorService;
import com.rihem.clinic.service.SpecialtyService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Patient: 1) choose a specialty  2) see its approved doctors.
// Only reads data, so GET only (the choice goes in the URL: ?specialtyId=3).
// Under /patient/ -> the filter lets only PATIENT in.
@WebServlet("/patient/doctors")
public class PatientDoctorsServlet extends HttpServlet {

    @Inject
    private SpecialtyService specialtyService;

    @Inject
    private DoctorService doctorService;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("specialties", specialtyService.getAll());

        String specialtyId = req.getParameter("specialtyId");
        if (specialtyId != null && !specialtyId.isBlank()) {
            try {
                req.setAttribute("doctors", doctorService.getActiveBySpecialty(Long.valueOf(specialtyId)));
            } catch (NumberFormatException e) {
                req.setAttribute("error", "Unknown specialty");
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/patient-doctors.jsp").forward(req, resp);
    }
}
