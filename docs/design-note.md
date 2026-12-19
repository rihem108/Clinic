# Design note: Clinic Appointment Booking

## Problem
A small clinic books appointments by phone and writes names in a paper diary, so patients forget and double bookings happen. The system lets patients see a doctor's free slots and book one, and lets each doctor set their own availability. Reception can book for patients who phone in.

## Users and roles
| Role | Logs in? | Can do |
| --- | --- | --- |
| PATIENT | Yes (registers an account) | List doctors, see free slots, book a slot, see their own appointments, cancel one up to 2 days before it starts |
| DOCTOR | Yes, after reception approves the account | Add and remove availability windows, view the daily schedule |
| RECEPTION | Yes | Book on behalf of a patient who phones or walks in, cancel any appointment at any time (including within 2 days), approve or reject doctor sign-ups, disable accounts |

Visitors who are not logged in can only see the doctor list. To book, a patient must register and log in, so every appointment belongs to a known account and a patient can only see or cancel their own. Each appointment still gets a cancellation code, as the brief asks (p. 6), so reception can find and cancel a booking by phone.

Doctor approval: a doctor who signs up gets status PENDING. They cannot log in, and they do not appear in the doctor list or the API until reception approves them (status ACTIVE). Patients get ACTIVE at registration. Reception accounts are created by the seed data at startup.

Cancellation rule: a patient can cancel only if the appointment starts more than 48 hours from now. Later than that, the patient must call reception, which can cancel at any time.

## User stories
1. As a patient, I register an account and log in.
2. As a patient, I see the doctors with their specialty and consultation length, and the free slots of one doctor on a chosen day.
3. As a patient, I book a free slot and receive a booking code, which identifies the appointment when I call reception.
4. As a patient, I see my appointments and cancel one of mine, if it starts more than 2 days (48 hours) from now.
5. As a doctor, I sign up with my specialty and consultation length; I can log in only after reception approves me.
6. As a doctor, I manage my availability windows and see my schedule for a chosen day.
7. As reception, I book an appointment for a patient who phones or walks in, and cancel any appointment.
8. As reception, I manage accounts: approve or reject doctor sign-ups, and disable an account.

## Data (ER diagram)

![ER diagram](erd.png)

| Entity | Fields |
| --- | --- |
| User | id, username, passwordHash, fullName, phone, role, status |
| Specialty | id, name |
| Doctor | id, consultationMinutes, specialty, user |
| AvailabilitySlot | id, doctor, startTime, endTime |
| Appointment | id, doctor, patient, startTime, endTime, cancellationCode, status |

Relationships:
- One specialty has many doctors.
- One doctor has many availability slots.
- One doctor has many appointments.
- One patient (User) books many appointments.
- One User account is linked to one doctor profile.

## Time
All times are `LocalDateTime` in the clinic's single time zone.

## The hard part: no overlap for the same doctor
Half-open intervals: an existing appointment conflicts when
`existing.startTime < requested.endTime AND existing.endTime > requested.startTime`
(same doctor, status BOOKED). 09:00-09:30 and 09:30-10:00 do not overlap; 09:00-10:00 and 09:30-10:00 do.
The check runs in `AppointmentService.book(...)`, a `@Transactional` method, never in a servlet or JSP.
A conflict returns a form error on the web and HTTP 409 from the API. Boundary cases get explicit unit tests.

## Risks
1. Two bookings for the same slot arrive at the same moment, and both pass the check before either is saved. Plan: inside the `@Transactional` booking method, first lock the doctor's row (pessimistic write lock), then run the overlap check, then insert. A second booking for the same doctor waits until the first transaction ends, then sees the new appointment and is refused. Tested with two threads booking the same slot: exactly one succeeds.
2. WildFly, the datasource and Maven do not agree. Plan: deploy a walking skeleton in week 1.
