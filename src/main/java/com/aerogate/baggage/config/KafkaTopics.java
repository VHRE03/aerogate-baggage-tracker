package com.aerogate.baggage.config;

/**
 * Central catalogue of the Apache Kafka topics used by the AeroGate baggage pipeline.
 *
 * <p>The topic names are part of the event-driven contract of the platform and must
 * not be changed once the producer increments are implemented. Every topic is
 * prefixed with {@code aerogate.} and grouped by domain:</p>
 *
 * <ul>
 *   <li>{@code aerogate.baggage.*} - baggage life-cycle events (check-in, security, sorting, loading, claim).</li>
 *   <li>{@code aerogate.flight.*} - flight operational events (gate changes, delays, ...).</li>
 * </ul>
 *
 * <p>Topic creation itself will be handled by {@code KafkaAdmin} with {@code NewTopic}
 * beans in Increment 2. The broker runs with {@code auto.create.topics.enable=false},
 * so any missing topic here would fail production at send time.</p>
 */
public final class KafkaTopics {

    /** Passenger checks baggage in at the counter. Key: bagTagId. */
    public static final String BAGGAGE_CHECKIN = "aerogate.baggage.checkin";

    /** Baggage passes the security X-ray checkpoint. Key: bagTagId. */
    public static final String BAGGAGE_SECURITY_SCANS = "aerogate.baggage.security-scans";

    /** Baggage is routed through the sorting facility conveyor belts. Key: bagTagId. */
    public static final String BAGGAGE_SORTING = "aerogate.baggage.sorting";

    /** Baggage is loaded into (or offloaded from) the aircraft cargo hold. Key: bagTagId. */
    public static final String BAGGAGE_LOADING = "aerogate.baggage.loading";

    /** Baggage is delivered to the arrival carousel and picked up by the passenger. Key: bagTagId. */
    public static final String BAGGAGE_CLAIM = "aerogate.baggage.claim";

    /** Flight operational alerts (gate changes, delays, cancellations, ...). Key: flightNumber. */
    public static final String FLIGHT_OPERATIONAL_ALERTS = "aerogate.flight.operational-alerts";

    private KafkaTopics() {
        throw new UnsupportedOperationException("Constant holder class must not be instantiated");
    }
}
