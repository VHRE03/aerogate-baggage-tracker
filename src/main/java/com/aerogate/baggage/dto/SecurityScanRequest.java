package com.aerogate.baggage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload to record the outcome of a security X-ray scan.
 */
@Schema(description = "Payload to record the outcome of a security X-ray scan.")
public record SecurityScanRequest(

        @Schema(description = "Unique baggage tag identifier.", example = "BAG-9001")
        @NotBlank(message = "bagTagId is mandatory")
        @Pattern(regexp = "^BAG-\\d{4,8}$", message = "bagTagId must follow the format BAG-<digits>, e.g. BAG-9001")
        String bagTagId,

        @Schema(description = "Flight the baggage is travelling on.", example = "AG-402")
        @NotBlank(message = "flightNumber is mandatory")
        @Pattern(regexp = "^[A-Z]{2}-\\d{3}$", message = "flightNumber must follow the format AA-999, e.g. AG-402")
        String flightNumber,

        @Schema(description = "Result of the X-ray scan.", example = "CLEARED", allowableValues = {"CLEARED", "MANUAL_INSPECTION", "REJECTED"})
        @NotBlank(message = "scanStatus is mandatory")
        @Pattern(regexp = "^(CLEARED|MANUAL_INSPECTION|REJECTED)$", message = "scanStatus must be CLEARED, MANUAL_INSPECTION or REJECTED")
        String scanStatus,

        @Schema(description = "Identifier of the X-ray machine that performed the scan.", example = "XRAY-T1-07")
        @NotBlank(message = "xrayMachineId is mandatory")
        String xrayMachineId,

        @Schema(description = "Optional notes written by the security inspector (recommended when the scan is MANUAL_INSPECTION or REJECTED).", example = "Suspicious density detected, manual inspection required.")
        String inspectorNotes) {
}
