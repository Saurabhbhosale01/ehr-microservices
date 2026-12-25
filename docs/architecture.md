# EHR microservices architecture

Dec 25, 2026 · Vaibhav Shinde

## Overview

This is a personal learning project: an EHR backend built as five Spring Boot microservices, with AWS services emulated on one machine by LocalStack.

- **Business services:** patient, provider, appointment, payment and notification
- **Platform services:** API gateway, Eureka for discovery and Keycloak for login
- **Messaging:** SNS and SQS, so services react to events without calling each other
- **Data:** one PostgreSQL database per service, holding only fake patient data

## System architecture

Clients only ever talk to the gateway, and each service owns its data.

```
                              Client
                                |
                                v
  Eureka <---- look up ---- API Gateway ---- verify ----> Keycloak
                                |
      +--------------+----------+---+--------------+
      v              v              v              v
  +---------+   +----------+   +-------------+   +---------+   +--------------+
  | patient |   | provider |   | appointment |   | payment |   | notification |
  +---------+   +----------+   +-------------+   +---------+   +--------------+
   patient_db    provider_db    appointment_db    payment_db    notification_db

  REST:    appointment ---> patient, provider
  Stripe:  payment <------> Stripe (test mode)
  Events:  appointment <--> SNS/SQS <--> payment
           SNS/SQS -------> notification

  +-- LocalStack: AWS on your machine --------------------------------------+
  |  SNS topics to SQS queues, each with a dead-letter queue                |
  |  S3: documents and receipts                                             |
  |  Secrets Manager: passwords and payment keys                            |
  |  SES: email from notification                                           |
  +-------------------------------------------------------------------------+
```

Appointment calls patient and provider over REST because it needs an answer immediately. Everything after booking travels as events.

| Service | Owns |
| --- | --- |
| `patient-service` | Demographics, contacts, allergies |
| `provider-service` | Doctors, specialties, availability |
| `appointment-service` | Booking, cancelling, appointment status |
| `payment-service` | Payments and refunds, using Stripe in test mode |
| `notification-service` | Email, SMS and delivery history |

## AWS services on LocalStack

LocalStack's free Hobby plan covers the messaging and email this project needs.

| AWS service | Used for |
| --- | --- |
| SNS + SQS | Events between services, with a dead-letter queue per queue |
| S3 | Patient documents and receipts, through presigned URLs |
| SES | Emails, which LocalStack captures instead of sending |
| Secrets Manager | Database passwords and payment keys |
| Lambda (later) | Generating a PDF receipt when a payment completes |

**Free plan limits**

- **Not included:** RDS, ECS, ECR, EKS and MSK. PostgreSQL and Keycloak run as ordinary Docker containers instead.
- **No saved state:** resources disappear on restart, so Terraform or a startup script must recreate topics, queues and buckets.
- **Non-commercial use only:** expect to need a free account and an auth token. Keep the token in a git-ignored `.env` file.
- **To confirm:** S3 and Secrets Manager appear to be free and Cognito appears to be paid. Check the licensing table before relying on this.

Sources: [LocalStack pricing](https://www.localstack.cloud/pricing), [LocalStack licensing](https://docs.localstack.cloud/aws/licensing/)

## Events and booking flow

Two SNS topics carry the whole booking workflow.

| SNS topic | Published by | Consumed through SQS by |
| --- | --- | --- |
| `appointment-events` | appointment | payment, notification |
| `payment-events` | payment | appointment, notification |

1. The patient books. Appointment checks the patient and provider over REST.
2. Appointment saves the booking as `PENDING` and publishes `AppointmentCreated`.
3. Payment collects the money through Stripe and publishes `PaymentCompleted` or `PaymentFailed`.
4. Appointment marks the booking `CONFIRMED` or `CANCELLED` and publishes that change.
5. Notification emails the patient.

This is the saga pattern: one business transaction across services, without a shared database transaction.

## Payment flow with Stripe

`payment-service` uses Stripe in test mode, through the `stripe-java` SDK. Test cards are fake and no real money moves.

1. Payment receives `AppointmentCreated` from SQS and saves a `PENDING` payment.
2. It creates a Stripe Checkout Session, using the payment ID as the idempotency key so a retry does not create a second one.
3. The client gets the checkout URL from `payment-service`, and the patient pays on Stripe's page.
4. Stripe calls the service's webhook. The service verifies the signature and updates the payment.
5. It publishes `PaymentCompleted` or `PaymentFailed` to SNS. An unpaid session expires and counts as failed.

**Payment rules**

- **Trust the webhook, not the browser redirect:** a patient can close the tab, and a redirect can be faked.
- **Never handle card numbers:** Stripe's page collects them. `payment_db` stores only Stripe IDs, the amount and the status.
- **Expect repeated webhooks:** store each Stripe event ID and skip any already processed.
- **Keep Stripe replaceable:** it sits behind a `PaymentGateway` interface, with a fake version for early development and tests.

Stripe keys live in Secrets Manager. During development, the Stripe CLI forwards webhooks to the local machine.

## Design rules

- **Own your data:** a service never queries or joins another service's tables.
- **REST or events:** use REST when an answer is needed now, and events when others only need to know.
- **Handle duplicates:** SQS can deliver a message twice, so each consumer stores processed event IDs and skips repeats.
- **Publish reliably:** the outbox pattern saves the event in the same transaction as the data change.
- **Protect patient data:** events carry IDs, never patient details.
- **Stay portable:** the AWS endpoint URL lives in configuration, which keeps a later move to real AWS small.

## Tech stack and project layout

The existing `EHR` project becomes the parent of a multi-module Maven build.

| Area | Tools |
| --- | --- |
| Services | Java 21, Spring Boot 4.2, JPA, Liquibase |
| Communication | Spring Cloud Gateway, Eureka, Resilience4j, Spring Cloud AWS |
| Security | Keycloak, Spring Security |
| Infrastructure | Docker Compose, LocalStack, Terraform |
| Testing | JUnit, Testcontainers |
| Monitoring | OpenTelemetry, Grafana |

Open question: does Spring Cloud AWS support Spring Boot 4.2 yet? If not, use the AWS SDK for Java directly.

```
EHR/
├── pom.xml                 (parent)
├── compose.yaml            (PostgreSQL, LocalStack, Keycloak)
├── infra/                  (Terraform for LocalStack)
├── discovery-server/
├── api-gateway/
├── patient-service/
├── provider-service/
├── appointment-service/
├── payment-service/
└── notification-service/
```

## Build order

Get each step working before starting the next.

1. **Patient and provider services:** REST, JPA, Liquibase, tests
2. **Eureka and API gateway:** discovery and routing
3. **Keycloak:** JWT security and roles
4. **Appointment service:** REST calls with timeouts and circuit breakers
5. **LocalStack and notification service:** SNS, SQS, dead-letter queues, SES
6. **Payment service:** a fake gateway first, then Stripe; the full booking saga, idempotency, outbox
7. **S3 and Secrets Manager:** documents, receipts, credentials
8. **Monitoring, then Lambda:** tracing, metrics, PDF receipts
