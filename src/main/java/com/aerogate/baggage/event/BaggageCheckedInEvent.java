package com.aerogate.baggage.event;

import java.time.Instant;

/**
 * Emitted when a passenger checks baggage in at a counter.
 *
 * <p>Target topic: {@code aerogate.baggage.checkin} - message key: {@code bagTagId}
 * (guarantees that all events of one bag land in the same partition, preserving
 * per-bag ordering). Produced in Increment 4 / 6.</p>
 *
 * @param eventId            unique event identifier (UUID)
 * @param bagTagId           unique baggage tag identifier
 * @param passengerName      passenger who checked the bag in
 * @param flightNumber       flight the bag is checked in for
 * @param destinationAirport IATA 3-letter destination airport code
 * @param weightKg           declared baggage weight in kilograms
 * @param checkInCounter     counter where the check-in happened
 * @param occurredAt         instant when the check-in happened
 */
public record BaggageCheckedInEvent(
        String eventId,
        String bagTagId,
        String passengerName,
        String flightNumber,
        String destinationAirport,
        double weightKg,
        String checkInCounter,
        Instant occurredAt) {
}
