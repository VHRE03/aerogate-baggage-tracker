package com.aerogate.baggage;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Sanity check: the Spring Boot 4.x context loads correctly with the modularized
 * Kafka auto-configuration on the classpath (no broker needed yet, because no
 * producer/consumer or NewTopic beans exist in Increment 1).
 */
@SpringBootTest
class BaggageTrackerApplicationTests {

    @Test
    void contextLoads() {
    }
}
