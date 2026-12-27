package com.rihem.clinic.web;

import com.rihem.clinic.service.ReceptionService;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Reception creates an account for a new reception colleague.
// Under /reception/ -> the filter lets only RECEPTION in.
@WebServlet("/reception/staff")
public class ReceptionStaffServlet extends HttpServlet {

    @Inject
    private ReceptionService receptionService;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/reception-staff.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            receptionService.createReception(
                    req.getParameter("username"),
                    req.getParameter("password"),
                    req.getParameter("fullName"),
                    req.getParameter("phone"));
            resp.sendRedirect(req.getContextPath() + "/reception/staff?created=1");   // PRG
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("fieldErrors", e.getFieldErrors());   // R7: messages under each field
            doGet(req, resp);
        }
    }
}
