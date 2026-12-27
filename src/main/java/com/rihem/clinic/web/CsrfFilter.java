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
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

// CSRF protection (R6). Same @WebFilter pattern as Lab 2, Step 11.
// 1. Every session gets a secret random token (session attribute "csrfToken").
// 2. Every POST form sends it back in a hidden field named "csrf".
// 3. A POST without the right token is refused with 403.
// REST API (5c): there is no form, so the token comes in the header "X-CSRF-Token",
// for every method that changes something (POST, DELETE...).
// Another website can make the browser send a POST, but it cannot read our token.
@WebFilter("/*")
public class CsrfFilter implements Filter {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Inject
    private CurrentUser currentUser;

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession();
        String token = (String) session.getAttribute("csrfToken");
        if (token == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute("csrfToken", token);
        }

        boolean api = ApiError.isApi(req);
        // API and not logged in: nothing to protect, AuthenticationFilter answers 401
        boolean mustCheck = api
                ? currentUser.isLoggedIn() && !"GET".equals(req.getMethod())
                : "POST".equals(req.getMethod());

        if (mustCheck) {
            String sent = api ? req.getHeader("X-CSRF-Token") : req.getParameter("csrf");
            // MessageDigest.isEqual compares in constant time
            if (sent == null || !MessageDigest.isEqual(
                    sent.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8))) {
                if (api) {
                    ApiError.send(resp, 403, "Missing or wrong X-CSRF-Token header");
                } else {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                }
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
