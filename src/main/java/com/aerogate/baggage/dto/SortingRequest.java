package com.aerogate.baggage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload to record a routing decision of the sorting facility.
 */
@Schema(description = "Payload to record a routing decision of the sorting facility conveyor belts.")
public record SortingRequest(

        @Schema(description = "Unique baggage tag identifier.", example = "BAG-9001")
        @NotBlank(message = "bagTagId is mandatory")
        @Pattern(regexp = "^BAG-\\d{4,8}$", message = "bagTagId must follow the format BAG-<digits>, e.g. BAG-9001")
        String bagTagId,

        @Schema(description = "Flight the baggage is being routed for.", example = "AG-402")
        @NotBlank(message = "flightNumber is mandatory")
        @Pattern(regexp = "^[A-Z]{2}-\\d{3}$", message = "flightNumber must follow the format AA-999, e.g. AG-402")
        String flightNumber,

        @Schema(description = "Identifier of the conveyor belt that routed the bag.", example = "BELT-S3")
        @NotBlank(message = "conveyorBeltId is mandatory")
        String conveyorBeltId,

        @Schema(description = "Departure gate the bag is being routed towards.", example = "B12")
        @NotBlank(message = "assignedGate is mandatory")
        String assignedGate,

        @Schema(description = "Routing outcome.", example = "ROUTED_TO_GATE", allowableValues = {"ROUTED_TO_GATE", "REROUTED", "UNREADABLE_TAG"})
        @NotBlank(message = "routingStatus is mandatory")
        @Pattern(regexp = "^(ROUTED_TO_GATE|REROUTED|UNREADABLE_TAG)$", message = "routingStatus must be ROUTED_TO_GATE, REROUTED or UNREADABLE_TAG")
        String routingStatus) {
}
