# Auto Login

`auto-login` is a Spring Boot 3 demo project that compares a legacy multi-login experience with a JWT-based single sign-on flow. The app exposes a small backend for login, token validation, and session reporting, then serves static HTML pages that demonstrate the old and new navigation paths.

## What It Demonstrates

- Legacy login flow where each area requires its own login step.
- New login flow where one JWT can be reused across multiple modules.
- Role and email claims stored inside the JWT.
- Client-side session tracking with logout reporting.
- Optional email delivery of the user's session activity summary.

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Security
- JJWT
- Spring Mail
- Static HTML, CSS, and JavaScript pages

## Project Structure

```text
src/main/java/com/bhel/project
|- controller      // Login, gateway, and session-report endpoints
|- dto             // Request models for API payloads
|- model           // Simple user model used by the demo login flow
|- security        // JWT generation, validation, and filter configuration
`- service         // Email delivery for session activity reports

src/main/resources
|- application.properties
`- static
   |- index.html
   |- js/sso-session.js
   |- sso-*.html          // Controller-backed SSO module pages
   |- new/*.html          // Direct HTML demo pages for the new flow
   `- old/*.html          // Legacy flow pages
```

## Demo Credentials

- `admin / 1234` -> role `ADMIN`, email `admin@bhel.co.in`
- `user / 1234` -> role `USER`, email `user@bhel.co.in`

These demo users are hard-coded in [`OldController.java`](src/main/java/com/bhel/project/controller/OldController.java).

## Main Flow

1. Open `http://localhost:8080/`.
2. Choose the legacy flow or the new SSO flow.
3. Submit credentials through `POST /old/login`.
4. On successful login, the backend returns a JWT with `sub`, `role`, and `email` claims.
5. The browser stores the token in `localStorage` and reuses it across the new-system pages.
6. On logout, the frontend sends session details to `POST /session/log`.
7. If SMTP is configured, the backend emails the session activity summary.

## Key Routes

- `GET /` -> gateway home page
- `POST /old/login` -> validates demo credentials and returns a JWT
- `POST /session/log` -> records visited pages and optionally sends an email
- `GET /new/dashboard` -> secured dashboard route forwarded to the dashboard page
- `GET /new/hr` -> secured HR module page
- `GET /new/reports` -> secured reports module page
- `GET /new/internal-dashboard` -> secured internal dashboard page

## Configuration

Important properties live in [`application.properties`](src/main/resources/application.properties):

- `server.port=8080`
- `jwt.secret`
- `jwt.expiration-ms`
- `spring.mail.username`
- `spring.mail.password`
- `app.mail.activity.enabled`

Environment variables supported by default:

- `MAIL_USERNAME`
- `MAIL_PASSWORD`

If mail credentials are left at the placeholder values, the app will still run, but session-report emails will be skipped.

## Run Locally

### Prerequisites

- Java 17
- Maven 3.9 or later

### Start the application

```bash
mvn spring-boot:run
```

Then open `http://localhost:8080/`.

### Run tests

```bash
mvn test
```

## Notes

- There is no database in this demo; users are validated in code.
- The shared browser session helper lives in [`sso-session.js`](src/main/resources/static/js/sso-session.js).
- The `static/old` and `static/new` folders also contain UI demo pages used to illustrate the difference between repeated login and SSO-style navigation.
