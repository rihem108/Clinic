# REST API

Base URL (development): `http://localhost:8080/Clinic-1.0-SNAPSHOT/api`

- Requests and responses are JSON.
- Times are local times in the clinic's single time zone, format `2026-12-28T09:30:00`. Dates: `2026-12-28`.
- The API returns DTOs, never entities: no password hash, no username, no account status.
- Runnable examples: [`api.http`](api.http) (IntelliJ HTTP Client, "Run all requests in file").

## Authentication

The API uses the same session as the web pages.

1. `GET /login`: read the hidden field `csrf` in the page.
2. `POST /login` with `username`, `password`, `csrf` (form data). The session cookie is `JSESSIONID`.
3. Send this cookie with every request.
4. For `POST` and `DELETE`, also send the token in the header `X-CSRF-Token`. Without it: 403.

## Endpoints

| Method and path | Who | Success |
| --- | --- | --- |
| `GET /doctors` | Everyone, no login | 200 |
| `GET /doctors/{id}/slots?date=2026-12-28` | Any logged-in user | 200 |
| `POST /appointments` | PATIENT for themselves, RECEPTION for a patient | 201 |
| `DELETE /appointments/{code}` | PATIENT (own appointment, more than 48 h before), RECEPTION (any) | 204 |
| `GET /doctors/{id}/schedule?date=2026-12-28` | DOCTOR (own schedule), RECEPTION | 200 |

### GET /doctors
Approved (ACTIVE) doctors only.
```json
[ { "id": 1, "fullName": "Dr Omar", "specialty": "Cardiology", "consultationMinutes": 30 } ]
```

### GET /doctors/{id}/slots?date=
Free blocks of that day. `[]` when there are none.
```json
[ { "startTime": "2026-12-28T09:00:00", "endTime": "2026-12-28T09:30:00" } ]
```
Errors: 400 date missing or wrong, 401, 404 unknown or not approved doctor.

### POST /appointments
```json
{ "doctorId": 1, "startTime": "2026-12-28T09:30" }
```
Reception also sends `"patientUsername": "sami"`. For a patient this field is ignored: they always book for themselves.

201:
```json
{ "code": "3F9A1C07", "doctorId": 1, "doctorName": "Dr Omar", "patientName": "Sami",
  "startTime": "2026-12-28T09:30:00", "endTime": "2026-12-28T10:00:00", "status": "BOOKED" }
```
Errors: 400 missing or wrong field, time in the past, or time outside the doctor's slots; 401; 403 a doctor tries to book, or no CSRF token; 404 unknown doctor or patient; 409 time already taken, or the patient already has an appointment at that time.

### DELETE /appointments/{code}
204, no body. The appointment becomes CANCELLED and its time is free again.

Errors: 401; 403 not your appointment, wrong role, or no CSRF token; 404 unknown code; 409 already cancelled, or a patient cancels 48 hours or less before the start.

### GET /doctors/{id}/schedule?date=
Booked appointments of that day.
```json
[ { "startTime": "2026-12-28T09:30:00", "endTime": "2026-12-28T10:00:00",
    "patientName": "Sami", "patientPhone": "20123456" } ]
```
Errors: 400 date missing or wrong, 401, 403 patient or another doctor, 404 unknown doctor.

## Errors

Every error has the same body:
```json
{ "status": 409, "message": "Sorry, this time was just booked. Choose another one" }
```

| Code | Meaning |
| --- | --- |
| 400 | The request is wrong (missing field, bad date, invalid JSON, impossible time) |
| 401 | Not signed in |
| 403 | Signed in, but not allowed: wrong role, not yours, or missing CSRF token |
| 404 | Unknown doctor, patient, appointment or URL |
| 405, 415 | Wrong HTTP method, or the body is not `application/json` |
| 409 | Correct request, but the current state refuses it |
| 500 | Unexpected error. Details are only in the server log |

## Design choices

- **No CORS header.** The pages and the API have the same origin. Lab 5 uses `*` for development only and says never to ship it.
- **403 for "not yours"** (not 404), so the client knows the difference. The code is random, so it is hard to guess.
