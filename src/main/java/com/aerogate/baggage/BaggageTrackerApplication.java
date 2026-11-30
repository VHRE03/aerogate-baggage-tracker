package com.aerogate.baggage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the AeroGate Baggage Tracker.
 *
 * <p>Base application (Increment 1): a clean and functional Spring Boot 4.x service
 * that persists the baggage and flight life cycle in an in-memory H2 database and
 * exposes a documented REST API (OpenAPI / Swagger UI).</p>
 *
 * <p>Apache Kafka is intentionally NOT wired yet. The event contracts under
 * {@code com.aerogate.baggage.event} and the topic catalogue
 * {@link com.aerogate.baggage.config.KafkaTopics} are already frozen so that the
 * producer/consumer increments (2 to 9) can be implemented on top of this base
 * without touching the REST layer.</p>
 */
@SpringBootApplication
public class BaggageTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(BaggageTrackerApplication.class, args);
    }
}
