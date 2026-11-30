# AeroGate Baggage Tracker

Base project (**Increment 1**) of the AeroGate baggage tracking platform:
a clean, functional Spring Boot **4.x** service (Java 21) that persists the baggage
and flight life cycle in an in-memory **H2** database and exposes a documented REST
API (OpenAPI / Swagger UI).

Apache Kafka is **intentionally not wired yet**. The event contracts
(`com.aerogate.baggage.event`) and the topic catalogue
(`com.aerogate.baggage.config.KafkaTopics`) are already frozen; producers and
consumers are added step by step in **Increments 2 to 9** at the exact
`// TODO [Kafka Inc X]` hooks left in the service layer.

## Stack

| Component    | Version / Detail                                                        |
|--------------|-------------------------------------------------------------------------|
| Java         | 21 (virtual threads enabled, `record` DTOs/events, switch expressions)  |
| Spring Boot  | 4.0.x (modularized auto-configuration)                                  |
| Kafka client | Spring Kafka 4.x with Jackson 3 (`tools.jackson.*`)                     |
| Database     | H2 in memory (`jdbc:h2:mem:aerogatedb`)                                 |
| API docs     | springdoc-openapi (Swagger UI)                                          |
| Infra        | Docker Compose: Apache Kafka 4.0.0 (KRaft, no ZooKeeper) + Kafka UI     |

### Spring Boot 4.x integrity notes

- Kafka auto-configuration is **modularized**: the pom declares the official
  `spring-boot-starter-kafka` (and `spring-boot-starter-kafka-test` for tests).
  Adding only `org.springframework.kafka:spring-kafka` would NOT activate
  `KafkaAutoConfiguration` / `KafkaAdmin` and `NewTopic` beans would be silently ignored.
- The H2 console also has its own module now (`spring-boot-h2console`), declared explicitly.
- Spring Kafka 4.x uses Jackson 3, so the configured serializers are
  `org.springframework.kafka.support.serializer.JacksonJsonSerializer` /
  `JacksonJsonDeserializer`.

## Requirements

- JDK 21+
- Docker (for Kafka and Kafka UI)

## Run the infrastructure

```bash
docker compose up -d          # Kafka broker on localhost:9092 + Kafka UI on http://localhost:8085
docker compose ps             # wait until kafka is healthy
```

## Run the application

```bash
./mvnw spring-boot:run
```

- Application: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:aerogatedb`, user `sa`, empty password)
- Kafka UI: http://localhost:8085 (cluster `aerogate-local-kraft`)

The application starts fine without Kafka in this increment: no producer, consumer
or `NewTopic` bean exists yet, so no broker connection is attempted. Once the
producer increments land, `spring.kafka.admin.fail-fast=true` will make startup
fail fast and explicitly if the broker is unreachable.

## Verify the Spring Boot 4.x dependency wiring

```bash
./mvnw dependency:tree -Dincludes=org.springframework.boot:spring-boot-starter-kafka,org.springframework.kafka:spring-kafka
./mvnw test-compile
./mvnw test
```

## Seed data (loaded on every start by `DataSeeder`)

**Flights**

| Flight | Destination | Gate | Carousel |
|--------|-------------|------|----------|
| AG-402 | MAD         | B12  | C-01     |
| AG-505 | LHR         | A04  | C-03     |
| AG-709 | JFK         | C19  | C-05     |

**Baggage (all in `CHECKED_IN`)**: BAG-9001 (AG-402), BAG-1001 (AG-505),
BAG-1002 (AG-505), BAG-1003 (AG-709), BAG-7777 (AG-402).

## REST API quick tour (Swagger UI is the recommended playground)

| Method | Path                              | Purpose                                             |
|--------|-----------------------------------|-----------------------------------------------------|
| POST   | `/api/v1/checkin`                 | Check a bag in (202 Accepted + `BaggageCheckedInEvent`) |
| POST   | `/api/v1/checkin/simulate-sequence` | Check in an ordered batch for one flight (partition affinity / FIFO demo) |
| POST   | `/api/v1/security/scans`          | Record an X-ray scan (headers `X-Terminal-Id`, `X-Operator-Id`) |
| POST   | `/api/v1/sorting/routes`          | Record a sorting routing decision (header `X-Terminal-Id`) |
| POST   | `/api/v1/ramp/loading`            | Record load/offload (header `X-Ramp-Crew-Id`)       |
| POST   | `/api/v1/ramp/claim`              | Record carousel delivery / pick-up (header `X-Airport-Code`) |
| POST   | `/api/v1/flights/alerts`          | Register an operational alert (header `X-Ops-Center`; `GATE_CHANGE` updates the flight gate) |
| GET    | `/api/v1/tracking/baggage`        | Current state of all bags (`?flightNumber=` filter) |
| GET    | `/api/v1/tracking/baggage/{bagTagId}/history` | Full chronological audit trail of one bag |
| GET    | `/api/v1/tracking/flights`        | Active flights                                      |
| GET    | `/api/v1/tracking/alerts`         | Emitted operational alerts                          |

## Baggage life cycle (persisted stages)

```
CHECKED_IN -> SECURITY_CLEARED / MANUAL_INSPECTION / SECURITY_REJECTED
           -> SORTED / SORTING_EXCEPTION
           -> LOADED_AIRCRAFT / OFFLOADED_AIRCRAFT
           -> ON_CAROUSEL -> CLAIMED_BY_PASSENGER
```

## Kafka roadmap (increments on top of this base)

1. ~~Base project: H2 + REST + OpenAPI~~ (this repo)
2. `KafkaAdmin` configuration with `NewTopic` beans for the six `aerogate.*` topics
3. Producer/consumer foundations (`KafkaTemplate`, consumer groups)
4. `CheckInProducer` -> `aerogate.baggage.checkin` (key: `bagTagId`)
5. First consumer + retry/error handling
6. Partition affinity & FIFO ordering tests with the batch simulation endpoint
7. Full pipeline producers (security, sorting, loading, claim, flight alerts) with custom headers
8. End-to-end correlation: consumers updating the H2 audit trail from Kafka events
9. Observability, monitoring and resilience tuning
