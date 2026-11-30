package com.aerogate.baggage.event;

import java.time.Instant;

/**
 * Emitted when baggage is routed through the sorting facility conveyor belts.
 *
 * <p>Target topic: {@code aerogate.baggage.sorting} - message key: {@code bagTagId}.
 * Produced in Increment 7 with {@code X-Terminal-Id} and {@code X-Operator-Id} headers.</p>
 *
 * @param eventId        unique event identifier (UUID)
 * @param bagTagId       unique baggage tag identifier
 * @param flightNumber   flight the bag is being routed for
 * @param conveyorBeltId identifier of the sorting conveyor belt
 * @param assignedGate   departure gate the bag is being routed towards
 * @param routingStatus  routing outcome: ROUTED_TO_GATE, REROUTED or UNREADABLE_TAG
 * @param occurredAt     instant when the routing decision happened
 */
public record BaggageSortedEvent(
        String eventId,
        String bagTagId,
        String flightNumber,
        String conveyorBeltId,
        String assignedGate,
        String routingStatus,
        Instant occurredAt) {
}
