# Tomato Live --- Architecture

**Stack:** Java 21 · Spring Boot · Spring Security · JWT · Spring Data
JPA · MySQL

> This document describes the current starter implementation. It
> distinguishes working baseline functionality from components that are
> still incomplete. An endpoint existing does not mean its full
> production workflow is implemented.

## 1. System overview

Tomato Live is a backend for food-order creation, order-status
management, rider location updates, dispatch offers, customer tracking,
and payment-webhook handling.

``` mermaid
flowchart TD
    C[Customer / Postman] --> API[Spring Boot REST API]
    R[Restaurant / Postman] --> API
    D[Rider / Postman] --> API
    API --> SEC[Spring Security + JWT filter]
    SEC --> AUTH[Authentication module]
    SEC --> ORD[Order module]
    SEC --> LOC[Rider location endpoint]
    SEC --> DIS[Dispatch offers endpoint]
    SEC --> TRACK[Tracking SSE endpoint]
    API --> PAY[Payment webhook]
    API --> EVAL[Evaluation actor endpoint]
    AUTH --> DB[(MySQL)]
    ORD --> DB
    LOC -. current in-memory storage .-> MEM[(Application memory)]
    DIS -. current in-memory storage .-> MEM
    PAY -. current in-memory deduplication .-> MEM
    TRACK -. event publication incomplete .-> MEM
```

## 2. Main components

### Authentication and authorization

-   `POST /api/auth/register` registers a user. Public registration
    assigns the `CUSTOMER` role.
-   `POST /api/auth/login` validates credentials and returns a JWT.
-   The JWT filter validates bearer tokens and places the authenticated
    user and role in the Spring Security context.
-   Protected endpoints use authentication and role checks.
-   Test restaurant/rider roles have been assigned manually in the
    development database. Public registration must not allow a user to
    choose privileged roles.

### Order management

-   `POST /api/orders` creates an order for the authenticated customer.
-   An `Idempotency-Key` is required. Repeating the same key and same
    request returns the existing order; reusing the key with different
    request data is rejected.
-   `GET /api/orders/{id}` retrieves an order belonging to the
    authenticated customer.
-   `PATCH /api/orders/{id}/status` updates the order status after
    validating the state transition.

Current status flow:

``` text
PLACED → ACCEPTED → READY → PICKED_UP → DELIVERED
   └──────────────→ CANCELLED (where allowed)
```

The current controller has a broad role restriction for status updates
(`RESTAURANT`, `RIDER`, or `ADMIN`). The service validates state
transitions, but role-specific transition ownership still needs to be
enforced (restaurant for acceptance/readiness; rider for
pickup/delivery).

### Rider location

-   `POST /api/riders/{id}/location` is the location-ingestion endpoint.
-   The current starter stores location data in application memory.
-   Durable location history/current-location storage, location
    freshness handling, and offline detection after 60 seconds are not
    yet complete.

### Dispatch and offers

-   `GET /api/riders/{id}/offers` exposes rider offers.
-   The current offer storage is in-memory.
-   An asynchronous dispatch worker, nearest-available-rider selection,
    offer expiry/timeout, acceptance race protection, and rider-capacity
    enforcement are not yet complete.

### Live tracking

-   `GET /api/orders/{id}/track` is the SSE tracking endpoint.
-   The endpoint is a baseline; publishing real order/rider location
    events to connected customers is not yet complete.

### Payment webhook

-   `POST /api/payments/webhook` validates the request signature using
    the configured webhook secret and has in-memory duplicate-event
    tracking.
-   Durable webhook idempotency and integration with order
    payment/acceptance state are not yet complete.
-   The webhook secret must be supplied through an environment variable
    and must not be committed.

### Evaluation endpoint

-   `POST /api/eval/actors` is a test-support endpoint controlled by
    `EVAL_ENABLED`.
-   Keep it disabled outside the intended evaluation environment unless
    its access controls have been reviewed.

## 3. Data model

The current persistent entities include:

### User (`users`)

  Field          Purpose
  -------------- -----------------------------------------------
  `id`           Primary key
  `name`         User display name
  `email`        Unique login identifier
  `password`     BCrypt password hash
  `role`         `CUSTOMER`, `RESTAURANT`, `RIDER`, or `ADMIN`
  `created_at`   Creation timestamp

### Order (`orders`)

  Field               Purpose
  ------------------- --------------------------------------------
  `id`                Primary key
  `customer_id`       Foreign key to `users.id`
  `total`             Order total
  `status`            Current order state
  `idempotency_key`   Unique key for safe order-creation retries
  `created_at`        Creation timestamp

Relationship:

``` mermaid
erDiagram
    USERS ||--o{ ORDERS : places
    USERS {
        bigint id PK
        varchar name
        varchar email UK
        varchar password
        varchar role
        datetime created_at
    }
    ORDERS {
        bigint id PK
        bigint customer_id FK
        decimal total
        varchar status
        varchar idempotency_key UK
        datetime created_at
    }
```

Rider locations, dispatch offers, and webhook deduplication are
currently held in memory rather than represented as durable database
entities.

## 4. API surface

  Method    Endpoint                      Purpose
  --------- ----------------------------- ---------------------------------------------
  `POST`    `/api/auth/register`          Register a customer
  `POST`    `/api/auth/login`             Authenticate and obtain JWT
  `POST`    `/api/orders`                 Create an order; requires `Idempotency-Key`
  `GET`     `/api/orders/{id}`            Retrieve an owned order
  `PATCH`   `/api/orders/{id}/status`     Change order status
  `POST`    `/api/riders/{id}/location`   Submit rider coordinates
  `GET`     `/api/riders/{id}/offers`     List rider offers
  `GET`     `/api/orders/{id}/track`      SSE tracking endpoint
  `POST`    `/api/payments/webhook`       Receive signed payment webhook
  `POST`    `/api/eval/actors`            Create evaluation actors when enabled

## 5. Key design choices and trade-offs

-   **Spring Boot** provides REST controllers, dependency injection,
    validation, and application configuration in one Java service.
-   **JWT** supports stateless authentication for API requests. Role
    claims are used for authorization; privileged roles must be
    provisioned securely.
-   **MySQL + JPA** persist users and orders and enforce relational
    integrity, including the order-to-customer foreign key.
-   **Idempotency keys** prevent duplicate order creation when a client
    retries a request.
-   **In-memory state** keeps the starter simple to run locally, but it
    is not durable, is not shared across multiple application instances,
    and is unsuitable for reliable dispatch, location, or webhook
    processing.
-   **SSE** is the selected tracking transport in the starter API. Real
    event publication and reconnect/replay behavior still need
    implementation.

## 6. Required work before production / full evaluation

1.  Implement a durable asynchronous dispatch queue and worker; keep
    dispatch processing outside the HTTP request.
2.  Select the nearest eligible online rider, enforce radius and
    capacity, and prevent concurrent double assignment.
3.  Add offer expiry (30 seconds), acceptance locking/atomicity, and
    fallback to the next rider.
4.  Persist rider locations and implement the five-second ingestion path
    and 60-second offline rule.
5.  Publish real order and location events through SSE and define
    reconnect behavior.
6.  Make payment webhook deduplication durable and connect successful
    payment to the order workflow.
7.  Enforce role-specific status transitions and verify
    order/rider/restaurant ownership.
8.  Add integration tests, including concurrent dispatch/acceptance
    tests and the required evaluation scenarios.
9.  Implement the AI support tool workflow using actual order data only;
    do not fabricate order status.
10. Add production configuration, secret management, rate limiting,
    monitoring, and database backup procedures.

## 7. Local configuration and deployment notes

-   Java 21 and Maven are required to build and run the service.
-   MySQL must be available and the `tomato_live` database created.
-   Configure `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and
    `PAYMENT_WEBHOOK_SECRET` through environment variables.
-   Do not commit real passwords, tokens, or secrets.
-   The public API URL is assigned by the hosting provider after
    deployment. A local URL such as `http://localhost:8080` is not a
    live public link.
