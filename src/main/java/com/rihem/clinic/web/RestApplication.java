package com.rihem.clinic.web;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

// Activates JAX-RS. Every @Path is relative to /api (Lab 5, Step 1).
@ApplicationPath("/api")
public class RestApplication extends Application {
}
