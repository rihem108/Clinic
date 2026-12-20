package com.rihem.clinic.web;

import com.rihem.clinic.service.SpecialtyService;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/specialties")
public class SpecialtyServlet extends HttpServlet {

    @Inject
    private SpecialtyService specialtyService;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("specialties", specialtyService.getAll());
        req.getRequestDispatcher("/WEB-INF/views/specialties.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            specialtyService.create(req.getParameter("name"));
            resp.sendRedirect(req.getContextPath() + "/specialties");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }
}
