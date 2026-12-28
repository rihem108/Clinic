# Clinic Appointment Booking

Patients book free slots, doctors set their availability, and reception books, cancels and approves accounts.
Jakarta EE 11 (Servlet/JSP, JAX-RS, CDI, EJB, JPA), Java 25, WildFly, PostgreSQL.

## Requirements
JDK 25, WildFly (checked with 42.0.1.Final), PostgreSQL (checked with 16), and the PostgreSQL JDBC driver jar renamed to `postgresql.jar`.

## Setup
1. Create the database (pick your own password):
   ```sql
   CREATE USER clinic PASSWORD 'choose-a-password';
   CREATE DATABASE clinic OWNER clinic;
   ```
2. Start WildFly with JDK 25. On Windows, in its `bin` folder:
   `set "JAVA_HOME=C:\path\to\jdk-25"` then `standalone.bat`
3. In a second terminal with the same JAVA_HOME, from the folder holding
   `postgresql.jar`, set CLINIC_DB_URL, CLINIC_DB_USER and CLINIC_DB_PASSWORD.
4. Run once:
   `WILDFLY_HOME\bin\jboss-cli.bat --connect --resolve-parameter-values --file=PATH\config\wildfly-postgresql.cli`
5. Build: `./mvnw clean package` (Windows: `mvnw.cmd clean package`).
6. Copy `target/Clinic.war` to `WILDFLY_HOME/standalone/deployments/`.
7. Open http://localhost:8080/Clinic

## Demo accounts (created at startup)
| Role | Username | Password |
| --- | --- | --- |
| Reception | reception | Reception123 |
| Doctor | doctor | Doctor123 |
| Patient | patient | Patient123 |

These passwords are public: for demonstration only. The seeded `doctor` account has no doctor profile; to try the doctor flow, sign up a new doctor and approve it as reception.

## Tests
`./mvnw test` (uses in-memory H2; no server needed).

## Documentation
[API](docs/api.md) · [Design note](docs/design-note.md) · [Security](docs/security.md) · [Production checklist](PRODUCTION_CHECKLIST.md) · [AI usage](AI_USAGE.md) · [ER diagram](docs/erd.png)
