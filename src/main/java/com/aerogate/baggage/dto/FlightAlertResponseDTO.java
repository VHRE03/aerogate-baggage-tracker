package com.aerogate.baggage.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Read model of a flight operational alert.
 */
@Schema(description = "Operational alert emitted for a flight.")
public record FlightAlertResponseDTO(

        @Schema(description = "Public unique alert identifier.", example = "ALT-3f2c9a10-8b7e-4d2a-9c1f-6e5d4c3b2a1f")
        String alertId,

        @Schema(description = "Flight affected by the alert.", example = "AG-402")
        String flightNumber,

        @Schema(description = "Type of operational alert.", example = "GATE_CHANGE")
        String alertType,

        @Schema(description = "Gate before the change.", example = "B12")
        String previousGate,

        @Schema(description = "Gate after the change.", example = "B15")
        String newGate,

        @Schema(description = "Reason of the alert.", example = "Aircraft swap due to late inbound rotation.")
        String reason,

        @Schema(description = "Instant when the alert was raised.", example = "2026-11-30T09:20:00Z")
        Instant occurredAt) {
}
