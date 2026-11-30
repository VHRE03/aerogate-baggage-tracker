package com.aerogate.baggage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload to record baggage delivery at the arrival carousel.
 */
@Schema(description = "Payload to record baggage delivery at the arrival carousel.")
public record ClaimRequest(

        @Schema(description = "Unique baggage tag identifier.", example = "BAG-9001")
        @NotBlank(message = "bagTagId is mandatory")
        @Pattern(regexp = "^BAG-\\d{4,8}$", message = "bagTagId must follow the format BAG-<digits>, e.g. BAG-9001")
        String bagTagId,

        @Schema(description = "Arrival flight the baggage belongs to.", example = "AG-402")
        @NotBlank(message = "flightNumber is mandatory")
        @Pattern(regexp = "^[A-Z]{2}-\\d{3}$", message = "flightNumber must follow the format AA-999, e.g. AG-402")
        String flightNumber,

        @Schema(description = "Arrival carousel where the bag was delivered.", example = "C-01")
        @NotBlank(message = "arrivalCarousel is mandatory")
        String arrivalCarousel,

        @Schema(description = "Claim status.", example = "ON_CAROUSEL", allowableValues = {"ON_CAROUSEL", "CLAIMED", "CLAIMED_BY_PASSENGER"})
        @NotBlank(message = "claimStatus is mandatory")
        @Pattern(regexp = "^(ON_CAROUSEL|CLAIMED|CLAIMED_BY_PASSENGER)$", message = "claimStatus must be ON_CAROUSEL, CLAIMED or CLAIMED_BY_PASSENGER")
        String claimStatus) {
}
