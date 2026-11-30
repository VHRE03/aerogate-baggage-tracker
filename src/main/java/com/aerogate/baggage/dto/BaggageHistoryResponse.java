package com.aerogate.baggage.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Complete chronological trace of one piece of baggage: its current stage plus the
 * ordered list of every audit entry recorded so far.
 */
@Schema(description = "Complete chronological trace of one piece of baggage.")
public record BaggageHistoryResponse(

        @Schema(description = "Baggage tag the trace belongs to.", example = "BAG-9001")
        String bagTagId,

        @Schema(description = "Current life-cycle stage of the bag.", example = "SORTED")
        String currentStage,

        @Schema(description = "Audit entries ordered from the first recorded event to the last one.")
        List<BaggageAuditLogResponseDTO> auditTrail) {
}
