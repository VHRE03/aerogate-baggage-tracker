package com.aerogate.baggage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload to register an operational alert for a flight. When the alert type
 * is {@code GATE_CHANGE}, the assigned gate of the flight is updated in H2.
 */
@Schema(description = "Payload to register an operational alert for a flight (gate change, delay, ...).")
public record FlightAlertRequest(

        @Schema(description = "Flight affected by the alert.", example = "AG-402")
        @NotBlank(message = "flightNumber is mandatory")
        @Pattern(regexp = "^[A-Z]{2}-\\d{3}$", message = "flightNumber must follow the format AA-999, e.g. AG-402")
        String flightNumber,

        @Schema(description = "Type of operational alert.", example = "GATE_CHANGE", allowableValues = {"GATE_CHANGE", "DELAYED", "CANCELLED", "CAROUSEL_CHANGE"})
        @NotBlank(message = "alertType is mandatory")
        @Pattern(regexp = "^(GATE_CHANGE|DELAYED|CANCELLED|CAROUSEL_CHANGE)$", message = "alertType must be GATE_CHANGE, DELAYED, CANCELLED or CAROUSEL_CHANGE")
        String alertType,

        @Schema(description = "Gate before the change (only meaningful for GATE_CHANGE).", example = "B12")
        String previousGate,

        @Schema(description = "Gate after the change (mandatory when alertType is GATE_CHANGE).", example = "B15")
        String newGate,

        @Schema(description = "Human-readable reason for the alert.", example = "Aircraft swap due to late inbound rotation.")
        String reason) {
}
