# Helthify EHR

A  project: the backend of an Electronic Health Record (EHR) system, built with Spring Boot, PostgreSQL and Keycloak. It is multi-tenant, which means each practice (clinic) gets its own database schema and its own Keycloak realm.

All patient data in this project is fake.

## Contents

- [What is built so far](#what-is-built-so-far)
- [How it works](#how-it-works)
- [Tech stack](#tech-stack)
- [Project layout](#project-layout)
- [Run it locally](#run-it-locally)
- [API](#api)
- [Known gaps](#known-gaps)
- [Future plan](#future-plan)

## What is built so far

- **Patient API:** create, get, list (paged), update and archive.
- **Provider API:** create, get, list (paged, filter by specialty), update and archive.
- **Practice API:** create, get and list (paged). Creating a practice also sets up its schema and realm.
- **Schema per practice:** a new PostgreSQL schema is created for each practice, and Liquibase creates the `patients` and `providers` tables inside it.
- **Realm per practice:** a new Keycloak realm is created for each practice, with the `healthify-app` client and the roles `PRACTICE_ADMIN`, `FRONT_DESK`, `PROVIDER` and `PATIENT`.
- **JWT security:** every endpoint needs a Keycloak token. Tokens are accepted only from the platform realm or from the realm of an `ACTIVE` practice.
- **One response format:** every endpoint returns the same JSON shape, and errors are driven by one `ResponseCode` enum.
- **Validation:** request bodies are checked with Bean Validation, and field errors come back in the response.
- **Swagger UI:** API docs with an Authorize button for the JWT.
- **Docker Compose:** PostgreSQL and Keycloak for local development.

## How it works

### One service, one package per feature

The core EHR is a single Spring Boot service named `helthify`. Each feature (`patient`, `provider`, `practice`) is a package inside it, and shared code lives in `common`.

### Creating a practice

`POST /api/v1/practices` does these steps:

1. Turn the practice name into a schema name, for example `City Clinic` becomes `city_clinic`. Reserved names such as `public` and `master` are rejected.
2. Save the practice in `public.practices` with status `CREATING`.
3. Create the PostgreSQL schema and run the tenant Liquibase changelog in it.
4. Create the Keycloak realm with the same name, with its client and roles.
5. Set the status to `ACTIVE`. If step 3 or 4 fails, the status becomes `FAILED`.

```
                        POST /api/v1/practices
                                 |
                                 v
                         +---------------+
                         |   helthify    |
                         +---------------+
                          |             |
             create schema|             |create realm
                          v             v
  +-------------------------------+   +---------------------------+
  | PostgreSQL: helthify_db       |   | Keycloak                  |
  |   public       -> practices   |   |   helthify   (platform)   |
  |   city_clinic  -> patients,   |   |   city_clinic (practice)  |
  |                   providers   |   |                           |
  +-------------------------------+   +---------------------------+
```

### Login and tokens

There is no single token issuer, because each practice has its own realm. For each request, Spring reads the `iss` claim of the token and trusts it only if:

- it points to this project's Keycloak, and
- the realm is the platform realm (`helthify`) or belongs to an `ACTIVE` practice.


## Tech stack

| Area | Tools |
| --- | --- |
| Language and framework | Java 21, Spring Boot 4.2.1 |
| Web and data | Spring Web MVC, Spring Data JPA, Bean Validation |
| Database | PostgreSQL 16, Liquibase |
| Security | Keycloak 26, Spring Security OAuth2 resource server, Keycloak admin client |
| API docs | springdoc-openapi (Swagger UI) |
| Build and tooling | Maven (multi-module), Lombok, Docker Compose |

## Project layout

```
EHR/
├── pom.xml                      parent POM
├── docker/
│   ├── docker-compose.yaml      PostgreSQL and Keycloak
│   ├── init-postgres/           creates the keycloak database
│   └── .env                     passwords (git-ignored, create it yourself)
└── helthify/
    ├── pom.xml
    └── src/main/
        ├── java/com/helthyfy/
        │   ├── common/          security, Swagger, response format, exceptions, schema creation
        │   ├── keycloak/        admin client and realm creation
        │   ├── patient/
        │   ├── provider/
        │   └── practice/
        └── resources/
            ├── application.yml
            └── db/changelog/    Liquibase changelogs (public and tenant)
```

Each feature package has the same layers: `controller`, `service`, `repository`, `entity`, `dto` and `mapper`.

## Run it locally

### What you need

- Java 21
- Docker with Docker Compose

### 1. Create `docker/.env`

This file is git-ignored. Create it with your own values:

```
POSTGRES_PASSWORD=change-me
KEYCLOAK_ADMIN_PASSWORD=change-me
KEYCLOAK_ADMIN_CLIENT_SECRET=filled-in-step-3
```

### 2. Start PostgreSQL and Keycloak

```bash
cd docker
docker compose up -d
```

| Service | Address |
| --- | --- |
| PostgreSQL | `localhost:5437`, database `helthify_db`, user `ehr` |
| Keycloak | `http://localhost:8092`, user `admin` |

### 3. Set up Keycloak once

Log in to the Keycloak admin console and do this by hand:

1. In the `master` realm, create a client named `healthify-app` with client authentication and service accounts turned on. Give its service account the right to create realms (for example the `create-realm` role).
2. Copy the client secret into `KEYCLOAK_ADMIN_CLIENT_SECRET`.
3. Create a realm named `helthify`. This is the platform realm.
4. In the `helthify` realm, create a client that allows direct access grants, and a test user with a password.

### 4. Run the application

The application does not read `docker/.env` by itself, so export the values first:

```bash
export POSTGRES_PASSWORD=change-me
export KEYCLOAK_ADMIN_CLIENT_SECRET=your-client-secret
./mvnw -pl helthify spring-boot:run
```

The application starts on port `8085`.

| Variable | Needed | Default |
| --- | --- | --- |
| `POSTGRES_PASSWORD` | Yes | none |
| `KEYCLOAK_ADMIN_CLIENT_SECRET` | Yes | none |
| `KEYCLOAK_BASE_URL` | No | `http://localhost:8092` |
| `KEYCLOAK_ADMIN_CLIENT_ID` | No | `healthify-app` |


## Future plan

The order may change as the project goes on.

### Next: finish multi-tenancy and security

1. **Tenant routing:** read the realm from the JWT and run each patient and provider query in that practice's schema.
2. **Users:** create a practice admin user when a practice is created, then add APIs to invite staff, providers and patients into the realm.
3. **Role rules:** decide what `PRACTICE_ADMIN`, `FRONT_DESK`, `PROVIDER` and `PATIENT` may do, and make practice creation a platform-admin action.
4. **Own record only:** a patient can open only their own record, by linking the patient row to the Keycloak user.
5. **Clean-up:** move patient and provider to `HelthifyException`, and undo the schema when practice setup fails.

### Then: more EHR features

7. **Appointments:** booking, cancelling and status, with provider availability.

### Then: separate microservices and AWS on LocalStack

Payment and notification will be separate services, not packages in `helthify`. They will accept the same Keycloak tokens.

8. **LocalStack:** SNS topics and SQS queues with dead-letter queues, so services talk through events.
9. **Notification service:** listens to events and sends email through SES.
10. **Payment service:** a fake gateway first, then Stripe in test mode. The booking becomes a saga: appointment `PENDING`, then payment, then `CONFIRMED` or `CANCELLED`.
11. **Reliable events:** outbox pattern for publishing, and idempotent consumers for duplicate messages.
12. **API gateway:** one entry point once there is more than one service.
13. **S3 and Secrets Manager:** patient documents and receipts, and passwords and payment keys.
14. **Monitoring:** tracing and metrics with OpenTelemetry and Grafana.
15. **Lambda:** generate a PDF receipt when a payment completes.




## Suggestions and contributions
This is a learning project, so suggestions, corrections and contributions are welcome.

- **Suggestion or bug:** open an issue on this repository.
- **Code change:** fork the repository, create a branch, and open a pull request that explains what you changed and why.
