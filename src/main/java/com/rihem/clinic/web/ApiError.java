package com.rihem.clinic.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Used by the two filters. They run BEFORE JAX-RS, so ApiExceptionMapper cannot help them.
// setStatus + our own body (not sendError): sendError would show error.jsp, which is HTML.
public class ApiError {

    private ApiError() {}

    public static boolean isApi(HttpServletRequest req) {
        return req.getServletPath().equals("/api") || req.getServletPath().startsWith("/api/");
    }

    // message is always a fixed text written by us, so it needs no JSON escaping
    public static void send(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"message\":\"" + message + "\",\"status\":" + status + "}");
    }
}
