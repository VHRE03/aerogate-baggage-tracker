package com.aerogate.baggage.event;

import java.time.Instant;

/**
 * Emitted when baggage passes the security X-ray checkpoint.
 *
 * <p>Target topic: {@code aerogate.baggage.security-scans} - message key: {@code bagTagId}.
 * Produced in Increment 7 with {@code X-Terminal-Id} and {@code X-Operator-Id} headers.</p>
 *
 * @param eventId        unique event identifier (UUID)
 * @param bagTagId       unique baggage tag identifier
 * @param flightNumber   flight the bag is travelling on
 * @param scanStatus     result of the X-ray scan: CLEARED, MANUAL_INSPECTION or REJECTED
 * @param xrayMachineId  identifier of the X-ray machine that performed the scan
 * @param inspectorNotes free-text notes written by the security inspector (nullable)
 * @param occurredAt     instant when the scan happened
 */
public record BaggageSecurityScannedEvent(
        String eventId,
        String bagTagId,
        String flightNumber,
        String scanStatus,
        String xrayMachineId,
        String inspectorNotes,
        Instant occurredAt) {
}
