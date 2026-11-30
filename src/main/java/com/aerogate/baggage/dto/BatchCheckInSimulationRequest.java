package com.aerogate.baggage.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload to simulate a full check-in batch for one flight. All bags of the
 * batch share the same {@code flightNumber}, which in later Kafka increments makes
 * them ideal to demonstrate partition affinity and FIFO ordering per key.
 */
@Schema(description = "Payload to simulate a check-in batch for one flight (all bags share the same key domain).")
public record BatchCheckInSimulationRequest(

        @Schema(description = "Ordered sequence of baggage tags to check in. The order is preserved so per-bag FIFO ordering can be verified later in Kafka.", example = "[\"BAG-2001\", \"BAG-2002\", \"BAG-2003\"]")
        @NotEmpty(message = "bagTagSequence must contain at least one bag tag")
        List<@NotBlank(message = "Every element of bagTagSequence is mandatory") @Pattern(regexp = "^BAG-\\d{4,8}$", message = "Every bag tag must follow the format BAG-<digits>") String> bagTagSequence,

        @Schema(description = "Flight all the bags of the batch are checked in for.", example = "AG-505")
        @NotBlank(message = "flightNumber is mandatory")
        @Pattern(regexp = "^[A-Z]{2}-\\d{3}$", message = "flightNumber must follow the format AA-999, e.g. AG-505")
        String flightNumber) {
}
