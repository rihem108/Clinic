package com.rihem.clinic.web;

import com.rihem.clinic.model.Role;
import com.rihem.clinic.service.AuthService;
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

    @Inject
    private AuthService authService;

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // CHANGED (5c): the path AFTER the server has cleaned it. getRequestURI() is the raw text
        // from the browser: "/css/../reception/home" starts with "/css/", so it was "public"
        // and opened the reception page without login!
        String path = req.getServletPath();
        if (req.getPathInfo() != null) {
            path = path + req.getPathInfo();   // REST: "/api" + "/doctors"
        }

        boolean isPublic = path.equals("/login")
                || path.equals("/signup")
                || path.equals("/")
                || path.equals("/index.jsp")
                || path.startsWith("/css/");

        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        // NEW (5d): reception disabled this account while it was signed in -> end the session now
        if (currentUser.isLoggedIn() && !authService.isActive(currentUser.getId())) {
            req.getSession().invalidate();
            if (ApiError.isApi(req)) {
                ApiError.send(resp, 401, "This account is disabled");
            } else {
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }

        // REST API (5c): JSON 401, never a redirect to the login PAGE.
        // Only GET /api/doctors is public. The roles are checked in AppointmentService.
        if (ApiError.isApi(req)) {
            boolean publicApi = path.equals("/api/doctors") && "GET".equals(req.getMethod());
            if (!publicApi && !currentUser.isLoggedIn()) {
                ApiError.send(resp, 401, "Please sign in first");
                return;
            }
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
