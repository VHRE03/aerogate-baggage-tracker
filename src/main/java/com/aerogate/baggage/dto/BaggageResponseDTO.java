package com.aerogate.baggage.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Read model of the current tracking state of a single piece of baggage.
 */
@Schema(description = "Current tracking state of a single piece of baggage.")
public record BaggageResponseDTO(

        @Schema(description = "Unique baggage tag identifier.", example = "BAG-9001")
        String bagTagId,

        @Schema(description = "Passenger who owns the bag.", example = "Alice Johnson")
        String passengerName,

        @Schema(description = "Flight the baggage is checked in for.", example = "AG-402")
        String flightNumber,

        @Schema(description = "IATA 3-letter destination airport code.", example = "MAD")
        String destinationAirport,

        @Schema(description = "Declared baggage weight in kilograms.", example = "23.5")
        double weightKg,

        @Schema(description = "Current life-cycle stage.", example = "CHECKED_IN")
        String currentStage,

        @Schema(description = "Last known physical location of the bag.", example = "Check-in Counter C-14")
        String lastLocation,

        @Schema(description = "Instant of the last state update.", example = "2026-11-30T09:15:30Z")
        Instant lastUpdatedAt) {
}
