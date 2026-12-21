package com.rihem.clinic.web;

import com.rihem.clinic.model.User;
import com.rihem.clinic.service.AuthService;
import com.rihem.clinic.service.CurrentUser;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Inject
    private AuthService authService;

    @Inject
    private CurrentUser currentUser;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        try {
            User user = authService.authenticate(username, req.getParameter("password"));
            req.getSession();        // make sure a session exists
            req.changeSessionId();   // new session id after login: prevents session fixation (R6)
            currentUser.login(user);
            resp.sendRedirect(req.getContextPath() + currentUser.getHomePath());
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }
}
