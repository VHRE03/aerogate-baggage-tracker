package com.aerogate.baggage.event;

import java.time.Instant;

/**
 * Emitted when baggage reaches the arrival carousel and is picked up by the passenger.
 *
 * <p>Target topic: {@code aerogate.baggage.claim} - message key: {@code bagTagId}.
 * Produced in Increment 7 with {@code X-Ramp-Crew-Id} and {@code X-Airport-Code} headers.</p>
 *
 * @param eventId        unique event identifier (UUID)
 * @param bagTagId       unique baggage tag identifier
 * @param flightNumber   arrival flight the bag belongs to
 * @param arrivalCarousel arrival carousel where the bag was delivered
 * @param claimStatus    ON_CAROUSEL when delivered, CLAIMED / CLAIMED_BY_PASSENGER when picked up
 * @param occurredAt     instant when the claim event happened
 */
public record BaggageClaimedEvent(
        String eventId,
        String bagTagId,
        String flightNumber,
        String arrivalCarousel,
        String claimStatus,
        Instant occurredAt) {
}
