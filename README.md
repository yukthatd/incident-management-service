# Incident Management Service

A REST API backend for a Freshdesk-style ticketing system. Clients raise tickets, support employees triage, comment on and resolve them, and a dashboard shows what needs attention.

## Tech stack

- Java 21, Spring Boot 4.2.0
- Spring Web (REST), Spring Data JPA, Bean Validation
- Spring Security with JWT authentication (JJWT) and BCrypt password hashing
- MySQL 8
- Maven, JUnit 5, Mockito

## Features

- Ticket lifecycle: create, view, filter, paginate, change status, delete
- Extra ticket fields: type, client, product area, team, fault, root cause, RCA shared, resolved time
- Comment thread on every ticket
- JWT login with roles: **CLIENT** and **EMPLOYEE**
- Clients only see their own tickets; employees see everything
- Dashboard: tickets per status, resolved tickets with RCA not shared, P1 tickets open for over 4 hours
- Consistent JSON errors (400, 401, 403, 404, 409)
- Secrets (DB password, JWT secret) come from environment variables

## Architecture

```
Controller  ->  Service  ->  Repository  ->  MySQL
 (HTTP)        (rules)       (queries)
```

- **Controllers** handle HTTP only.
- **Services** hold the business rules (ownership checks, status rules, timestamps).
- **DTOs** (`TicketResponse`, `CreateTicketRequest`, ...) control exactly what goes in and out of the API. The author of a ticket or comment is always taken from the login token, never from the request body.

## Roles and access

| Endpoint | Client | Employee |
|---|---|---|
| `POST /auth/register`, `POST /auth/login` | public | public |
| `GET /tickets`, `GET /tickets/{id}` | own tickets only | all tickets |
| `POST /tickets` | yes | yes |
| `GET/POST /tickets/{id}/comments` | own tickets only | all tickets |
| `PUT /tickets/{id}/status?status=` | no (403) | yes |
| `DELETE /tickets/{id}` | no (403) | yes |
| `GET /dashboard/summary` | no (403) | yes |

`/auth/register` always creates a CLIENT. Employees are promoted by an admin in the database.

## API overview

**Login**
```
POST /auth/login
{"email": "user@example.com", "password": "Test@1234"}
```
Returns a token. Send it on every other request as `Authorization: Bearer <token>`.

**Create a ticket**
```
POST /tickets
{"title": "Login fails", "description": "500 on login", "severity": 1,
 "type": "INCIDENT", "clientId": 1, "productAreaId": 1, "currentTeamId": 1}
```

**List with filters and pagination**
```
GET /tickets?status=OPEN&severity=1&page=0&size=20
```

**Valid statuses:** OPEN, IN_PROGRESS, IN_DISCUSSION, RESOLVED, CLOSED, REOPENED

## Running locally

**Prerequisites:** Java 21, MySQL 8, Maven (or use the included `mvnw`).

1. Create the database and tables:
   ```sql
   CREATE DATABASE incident_db;
   ```
   then run `schema.sql` from this repo against it.
2. Check the datasource URL and username in `src/main/resources/application.properties`.
3. Set two environment variables:
   ```
   DB_PASSWORD=<your mysql password>
   JWT_SECRET=<a random string of at least 32 characters>
   ```
4. Start the app:
   ```
   ./mvnw spring-boot:run
   ```
   The API runs on `http://localhost:8080`.

## Tests

```
./mvnw test -Dtest=TicketServiceTest
```
Unit tests for the ticket service (ownership rules, status handling, ticket creation) using Mockito, with no database needed.

## Roadmap

- Swagger / OpenAPI docs
- Ticket history (audit trail)
- Attachments
- Web UI

## Author

Built by Yuktha T D.