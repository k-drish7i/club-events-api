# Club Events REST API

## About
A university club event management REST API built with Spring Boot 4, Java 21, Spring Data JPA, Spring Security (JWT), and MySQL. Administrators manage the catalogue of club events (`Event`), while logged-in students discover events, sign up with optional guests (`Signup`), view or update their registrations, and cancel their sign-ups.

## Setup
1. Ensure **Java 21** and **MySQL 8.0+** are installed and running locally on port `3306`.
2. Run `setup.sql` in MySQL as `root` to create the `clubeventsdb` database and `clubeventsapp` user:
   ```bash
   mysql -u root -p < setup.sql

1. Run reset.sql to create the schema (app_users, events, signups) and insert sample data:

Bash
mysql -u clubeventsapp -pclubevents1234 clubeventsdb < reset.sql

2. Optional environment variables (defaults are provided in src/main/resources/application.properties):
- DB_PASSWORD (default: clubevents1234)
- JWT_SECRET (default: dev-only-club-events-secret-key-0123456789)
- CORS_ORIGINS (default: http://localhost:5500,http://127.0.0.1:5500,http://localhost:8080,null)

Sample Accounts (from reset.sql)
All sample accounts use the password password123:
- admin (ADMIN)
- mina (USER)
- omar (USER)

Run
1. Start the Spring Boot server:

Bash
./gradlew bootRun

2. Open Swagger UI in your browser:

http://localhost:8080/swagger-ui.html

3. Run automated tests:

Bash
./gradlew test

4. Run end-to-end HTTP requests using api.http in IntelliJ IDEA after running reset.sql.
   API
   All request and response payloads use Java record types (SignupAuthRequest, LoginRequest, AuthResponse, EventRequest, EventResponse, SignupRequest, SignupResponse).
   Code,Method,Path,Caller,Success,Failure Statuses
   A1,POST,/api/auth/signup,Anyone,201,"400, 409"
   A2,POST,/api/auth/login,Anyone,200 + token,"400, 401"
   P1,POST,/api/events,Admin,201 + Location,"400, 401, 403"
   P2,GET,/api/events?minSeats=,Anyone,200,400
   P3,GET,/api/events/{id},Anyone,200,404
   P4,PUT,/api/events/{id},Admin,200,"400, 401, 403, 404"
   P5,DELETE,/api/events/{id},Admin,204,"401, 403, 404, 409"
   C1,POST,/api/events/{id}/signups,Logged in → owner,201 + Location,"400, 401, 404, 409"
   C2,GET,/api/events/{id}/signups,Anyone,200,404
   C3,GET,/api/signups/mine,Logged in (own),200,401
   C4,GET,/api/signups/{id},Owner or Admin,200,"401, 403, 404"
   C5,PUT,/api/signups/{id},Owner only,200,"400, 401, 403, 404"
   C6,DELETE,/api/signups/{id},Owner or Admin,204,"401, 403, 404"

Rules
Validation order in SignupService: 400 (@Valid) → 404 (Not Found) → Rule B (400) → Rule A (409).

    Rule A (409 Conflict): A user cannot create a duplicate signup for an event they have already registered for (SignupService.createSignup).
        Exact message: you have already signed up for event {id}

    Rule B (400 Bad Request):
        Input range check (@Min(0) @Max(3) on SignupRequest.guests): guests must be between 0 and 3
        Remaining capacity check (SignupService.createSignup and SignupService.updateSignup, excluding the current signup's own seats on update): guests must be 0 to 3 and within remaining event seats

    Rule C (403 Forbidden): Only the owner of a signup may modify it (C5), and only the owner or an admin may view (C4) or delete (C6) it (SignupService).
        Exact message: only the owner may modify this signup

    Rule D (403 Forbidden): Only users with the ADMIN role may create (P1), update (P4), or delete (P5) events (SecurityConfig).
        Exact message: admin role required

    Parent Deletion Rule (409 Conflict): An event that still has signups cannot be deleted (EventService.deleteEvent).
        Exact message: cannot delete event {id} because it still has signups

Authentication
Passwords are hashed using BCrypt (BCryptPasswordEncoder). Plaintext passwords and hashes are never returned in API responses.

Logging in (POST /api/auth/login) or signing up (POST /api/auth/signup) issues a signed HS256 JWT valid for 30 minutes (JwtTokenService).

Protected endpoints require the HTTP header: Authorization: Bearer <token>.

Errors
Every error response (400, 401, 403, 404, 409) returns a consistent ApiError JSON body handled by GlobalExceptionHandler and SecurityConfig:

JSON
{
"timestamp": "2026-12-08T09:00:00Z",
"status": 409,
"error": "Conflict",
"message": "you have already signed up for event 2",
"path": "/api/events/2/signups",
"details": []
}

Client
A single-page vanilla HTML/JavaScript client is located at client/index.html.

Start the Spring Boot server (./gradlew bootRun), then open client/index.html in a browser (via VS Code Live Server on http://localhost:5500 or directly in the browser).

Supports all five R10 actions: (1) logging in and storing the JWT, (2) listing events with optional minSeats filtering, (3) creating a signup, (4) viewing the logged-in user's signups, and (5) displaying the server's ApiError message whenever a request is refused.

AI use
Tool used: Gemini (AI coding assistant).

How it was used: Used to help structure the Spring Boot project boilerplate (entities, DTO records, service validation flow, security configuration, JUnit tests, and the minimal HTML client) according to the course template and proposal feedback.

How it was verified: Every generated file was reviewed line by line, verified against MySQL schema validation (ddl-auto=validate), tested end-to-end with api.http and client/index.html, and verified with 15 passing JUnit tests via ./gradlew test.