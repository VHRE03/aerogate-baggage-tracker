package com.aerogate.baggage.event;

import java.time.Instant;

/**
 * Emitted when baggage is loaded into (or offloaded from) an aircraft cargo hold.
 *
 * <p>Target topic: {@code aerogate.baggage.loading} - message key: {@code bagTagId}.
 * Produced in Increment 7 with {@code X-Ramp-Crew-Id} and {@code X-Airport-Code} headers.</p>
 *
 * @param eventId             unique event identifier (UUID)
 * @param bagTagId            unique baggage tag identifier
 * @param flightNumber        flight the bag is loaded on / offloaded from
 * @param aircraftRegistration aircraft registration (tail number), e.g. EC-MZT
 * @param cargoHoldSection    cargo hold section where the container was placed
 * @param action              LOADED or OFFLOADED
 * @param occurredAt          instant when the ramp operation happened
 */
public record BaggageLoadedEvent(
        String eventId,
        String bagTagId,
        String flightNumber,
        String aircraftRegistration,
        String cargoHoldSection,
        String action,
        Instant occurredAt) {
}
