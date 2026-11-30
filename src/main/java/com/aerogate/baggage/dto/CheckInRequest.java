package com.aerogate.baggage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/**
 * Request payload to register (or re-register) a piece of baggage at a check-in counter.
 */
@Schema(description = "Payload to register a piece of baggage at a check-in counter.")
public record CheckInRequest(

        @Schema(description = "Unique baggage tag identifier printed on the sticker.", example = "BAG-9001")
        @NotBlank(message = "bagTagId is mandatory")
        @Pattern(regexp = "^BAG-\\d{4,8}$", message = "bagTagId must follow the format BAG-<digits>, e.g. BAG-9001")
        String bagTagId,

        @Schema(description = "Full name of the passenger who owns the bag.", example = "Alice Johnson")
        @NotBlank(message = "passengerName is mandatory")
        String passengerName,

        @Schema(description = "Flight the baggage is checked in for.", example = "AG-402")
        @NotBlank(message = "flightNumber is mandatory")
        @Pattern(regexp = "^[A-Z]{2}-\\d{3}$", message = "flightNumber must follow the format AA-999, e.g. AG-402")
        String flightNumber,

        @Schema(description = "IATA 3-letter destination airport code.", example = "MAD")
        @NotBlank(message = "destinationAirport is mandatory")
        @Pattern(regexp = "^[A-Z]{3}$", message = "destinationAirport must be a 3-letter IATA code, e.g. MAD")
        String destinationAirport,

        @Schema(description = "Declared baggage weight in kilograms.", example = "23.5")
        @Positive(message = "weightKg must be greater than zero")
        @DecimalMax(value = "99.0", message = "weightKg must be lower than 99 kg")
        double weightKg,

        @Schema(description = "Check-in counter where the bag was dropped off.", example = "C-14")
        @NotBlank(message = "checkInCounter is mandatory")
        String checkInCounter) {
}
