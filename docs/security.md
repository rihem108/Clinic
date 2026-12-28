# Security

| Topic | What the application does | Where |
| --- | --- | --- |
| Passwords | BCrypt hashes (cost 12 for seeded accounts); at least 8 characters at sign-up | DataSeeder, AccountValidator |
| Login | Same message for unknown user and wrong password; new session id after login | AuthService, LoginServlet |
| Roles | Pages under /patient, /doctor, /reception are limited to that role; the API checks roles in the service | AuthenticationFilter, AppointmentService |
| Ownership | A patient cancels only their own appointment; a doctor reads only their own schedule | AppointmentService |
| Disabled accounts | Session ends on the next request | AuthenticationFilter |
| CSRF | Random per-session token on every POST form and every state-changing API call | CsrfFilter |
| Session | HttpOnly cookie, no session id in URLs, 30 minute timeout | web.xml |
| Injection | JPQL with named parameters only | repository package |
| XSS | User text is printed with c:out | JSP views |
| Errors | Controlled error page and JSON errors, no stack traces | web.xml, ApiExceptionMapper |
| Double booking | Doctor and patient rows are locked before the overlap check | AppointmentService.book |
| Secrets | Database URL, user and password come from environment variables | config/wildfly-postgresql.cli |


