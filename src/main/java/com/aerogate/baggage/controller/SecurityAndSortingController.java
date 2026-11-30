package com.aerogate.baggage.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.aerogate.baggage.config.KafkaTopics;
import com.aerogate.baggage.dto.SecurityScanRequest;
import com.aerogate.baggage.dto.SortingRequest;
import com.aerogate.baggage.event.BaggageSecurityScannedEvent;
import com.aerogate.baggage.event.BaggageSortedEvent;
import com.aerogate.baggage.service.SecurityAndSortingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Security checkpoint and sorting facility REST API. Persists the operations in H2;
 * in Increment 7 the same operations will publish their events with terminal /
 * operator headers.
 */
@RestController
@Tag(name = "Security & Sorting", description = "Security X-ray scans and sorting facility routing. The returned events will be published to "
        + KafkaTopics.BAGGAGE_SECURITY_SCANS + " and " + KafkaTopics.BAGGAGE_SORTING + " in Kafka Increment 7.")
public class SecurityAndSortingController {

    private final SecurityAndSortingService securityAndSortingService;

    public SecurityAndSortingController(SecurityAndSortingService securityAndSortingService) {
        this.securityAndSortingService = securityAndSortingService;
    }

    @Operation(summary = "Record a security X-ray scan",
            description = "Updates the bag stage in H2 (SECURITY_CLEARED, MANUAL_INSPECTION or SECURITY_REJECTED) and returns the BaggageSecurityScannedEvent contract. "
                    + "TODO [Kafka Inc 7]: the event will be published with headers X-Terminal-Id and X-Operator-Id.")
    @PostMapping(path = "/api/v1/security/scans", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public BaggageSecurityScannedEvent recordSecurityScan(
            @RequestHeader(value = "X-Terminal-Id", defaultValue = "T1") String terminalId,
            @RequestHeader(value = "X-Operator-Id", defaultValue = "OP-101") String operatorId,
            @Valid @RequestBody SecurityScanRequest request) {
        return securityAndSortingService.registerSecurityScan(terminalId, operatorId, request);
    }

    @Operation(summary = "Record a sorting facility routing decision",
            description = "Updates the bag stage in H2 (SORTED or SORTING_EXCEPTION) and returns the BaggageSortedEvent contract. "
                    + "TODO [Kafka Inc 7]: the event will be published with headers X-Terminal-Id and X-Operator-Id.")
    @PostMapping(path = "/api/v1/sorting/routes", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public BaggageSortedEvent recordSortingRoute(
            @RequestHeader(value = "X-Terminal-Id", defaultValue = "T1") String terminalId,
            @Valid @RequestBody SortingRequest request) {
        return securityAndSortingService.routeBaggage(terminalId, request);
    }
}
