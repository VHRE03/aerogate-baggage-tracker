package com.aerogate.baggage.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Read model of one entry of the chronological baggage audit trail.
 */
@Schema(description = "One entry of the chronological audit trail of a bag.")
public record BaggageAuditLogResponseDTO(

        @Schema(description = "Auto-incremented audit entry id.", example = "1")
        Long id,

        @Schema(description = "Baggage tag the entry belongs to.", example = "BAG-9001")
        String bagTagId,

        @Schema(description = "Life-cycle stage reached.", example = "SECURITY_CLEARED")
        String stage,

        @Schema(description = "Details about the transition.", example = "Security scan CLEARED on X-ray machine XRAY-T1-07")
        String details,

        @Schema(description = "Instant when the entry was recorded.", example = "2026-11-30T09:18:00Z")
        Instant recordedAt) {
}
