package com.rihem.clinic.web;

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

// Same pattern as Lab 2, Step 11, now with a real check.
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
                || path.equals("/")
                || path.equals("/index.jsp")
                || path.startsWith("/css/");

        if (isPublic || currentUser.isLoggedIn()) {
            chain.doFilter(request, response);
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }
}
