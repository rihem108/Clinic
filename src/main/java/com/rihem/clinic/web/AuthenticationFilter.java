package com.rihem.clinic.web;

import com.rihem.clinic.model.Role;
import com.rihem.clinic.service.CurrentUser;
import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Same pattern as Lab 2, Step 11.
// Check 1: are you logged in?  Check 2: is this page for your role?
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    @Inject
    private CurrentUser currentUser;

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());

        boolean isPublic = path.equals("/login")
                || path.equals("/signup")
                || path.equals("/")
                || path.equals("/index.jsp")
                || path.startsWith("/css/");

        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        // Check 1: not logged in -> sign in page
        if (!currentUser.isLoggedIn()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Check 2: each area is for one role only (R6). Wrong role -> 403 Forbidden
        if ((path.startsWith("/patient/")   && !currentUser.hasRole(Role.PATIENT))
                || (path.startsWith("/doctor/")    && !currentUser.hasRole(Role.DOCTOR))
                || (path.startsWith("/reception/") && !currentUser.hasRole(Role.RECEPTION))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }
}
