package com.rihem.clinic.web;

import com.rihem.clinic.dto.ErrorDTO;
import com.rihem.clinic.service.AccessDeniedException;
import com.rihem.clinic.service.ConflictException;
import com.rihem.clinic.service.UnknownResourceException;
import com.rihem.clinic.service.ValidationException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

// ONE place that translates a Java exception into HTTP status + JSON body (R7).
// NOT in Chapter 5: ExceptionMapper is a JAX-RS interface, registered with @Provider
// like CorsFilter in Lab 5, Step 4. Without it, every method needs its own try/catch.
@Provider
public class ApiExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(ApiExceptionMapper.class.getName());

    @Override
    public Response toResponse(Exception e) {
        // Our own exceptions. The 3 special ones first: they are also ValidationExceptions.
        if (e instanceof AccessDeniedException)    return error(403, e.getMessage());
        if (e instanceof UnknownResourceException) return error(404, e.getMessage());
        if (e instanceof ConflictException)        return error(409, e.getMessage());
        if (e instanceof ValidationException)      return error(400, e.getMessage());

        // Errors found by JAX-RS itself: unknown URL (404), wrong method (405), not JSON (415)...
        if (e instanceof WebApplicationException w) {
            int status = w.getResponse().getStatus();
            return error(status, w.getResponse().getStatusInfo().getReasonPhrase());
        }
        // The body is not valid JSON
        if (e instanceof ProcessingException) {
            return error(400, "The request body is not valid JSON");
        }

        // A bug: details in the server log, NEVER in the answer
        LOG.log(Level.SEVERE, "API error", e);
        return error(500, "Something went wrong");
    }

    private Response error(int status, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDTO(status, message))
                .build();
    }
}
