package com.rihem.clinic.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// The three "interfaces". One servlet, three URLs:
//   /patient/home   -> patient-home.jsp
//   /doctor/home    -> doctor-home.jsp
//   /reception/home -> reception-home.jsp
// WHO may open which URL is checked in AuthenticationFilter, not here.
@WebServlet(urlPatterns = {"/patient/home", "/doctor/home", "/reception/home"})
public class HomeServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // getServletPath() gives "/patient/home", "/doctor/home" or "/reception/home"
        String role = req.getServletPath().split("/")[1];   // "patient", "doctor" or "reception"
        req.getRequestDispatcher("/WEB-INF/views/" + role + "-home.jsp").forward(req, resp);
    }
}
