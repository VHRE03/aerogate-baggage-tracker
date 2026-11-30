package com.aerogate.baggage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload to record a ramp operation: loading baggage into the aircraft
 * cargo hold or offloading it.
 */
@Schema(description = "Payload to record a ramp loading/offloading operation.")
public record LoadingRequest(

        @Schema(description = "Unique baggage tag identifier.", example = "BAG-9001")
        @NotBlank(message = "bagTagId is mandatory")
        @Pattern(regexp = "^BAG-\\d{4,8}$", message = "bagTagId must follow the format BAG-<digits>, e.g. BAG-9001")
        String bagTagId,

        @Schema(description = "Flight the baggage is loaded on or offloaded from.", example = "AG-402")
        @NotBlank(message = "flightNumber is mandatory")
        @Pattern(regexp = "^[A-Z]{2}-\\d{3}$", message = "flightNumber must follow the format AA-999, e.g. AG-402")
        String flightNumber,

        @Schema(description = "Aircraft registration (tail number).", example = "EC-MZT")
        @NotBlank(message = "aircraftRegistration is mandatory")
        String aircraftRegistration,

        @Schema(description = "Cargo hold section where the bag container was placed.", example = "HOLD-AFT-2")
        @NotBlank(message = "cargoHoldSection is mandatory")
        String cargoHoldSection,

        @Schema(description = "Ramp action performed.", example = "LOADED", allowableValues = {"LOADED", "OFFLOADED"})
        @NotBlank(message = "action is mandatory")
        @Pattern(regexp = "^(LOADED|OFFLOADED)$", message = "action must be LOADED or OFFLOADED")
        String action) {
}
