package com.aerogate.baggage.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Read model of an active flight.
 */
@Schema(description = "Active flight registered in AeroGate.")
public record FlightResponseDTO(

        @Schema(description = "Flight number.", example = "AG-402")
        String flightNumber,

        @Schema(description = "IATA 3-letter destination airport code.", example = "MAD")
        String destinationAirport,

        @Schema(description = "Departure gate currently assigned.", example = "B12")
        String assignedGate,

        @Schema(description = "Arrival carousel assigned for baggage delivery.", example = "C-01")
        String arrivalCarousel,

        @Schema(description = "Operational status.", example = "ACTIVE")
        String status) {
}
