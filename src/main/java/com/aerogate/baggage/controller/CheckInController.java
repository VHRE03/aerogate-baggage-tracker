package com.aerogate.baggage.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.aerogate.baggage.config.KafkaTopics;
import com.aerogate.baggage.dto.BatchCheckInSimulationRequest;
import com.aerogate.baggage.dto.CheckInRequest;
import com.aerogate.baggage.event.BaggageCheckedInEvent;
import com.aerogate.baggage.service.CheckInService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Check-in counter REST API. Persists the check-in in H2 and answers with the
 * {@link BaggageCheckedInEvent} contract (HTTP 202 Accepted).
 */
@RestController
@RequestMapping(path = "/api/v1/checkin", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Check-In", description = "Check-in counter operations. The returned BaggageCheckedInEvent will be published to the topic "
        + KafkaTopics.BAGGAGE_CHECKIN + " in Kafka Increments 4 and 6.")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @Operation(summary = "Register a baggage check-in",
            description = "Persists the bag in H2 (stage CHECKED_IN) and returns the BaggageCheckedInEvent contract with 202 Accepted. "
                    + "TODO [Kafka Inc 4 / Inc 6]: the same event will be published to " + KafkaTopics.BAGGAGE_CHECKIN
                    + " using bagTagId as key.")
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public BaggageCheckedInEvent checkInBaggage(@Valid @RequestBody CheckInRequest request) {
        return checkInService.registerCheckIn(request);
    }

    @Operation(summary = "Simulate a check-in sequence for one flight",
            description = "Checks in an ordered batch of bags for the same flight, preserving the submitted order. "
                    + "Useful to demonstrate partition affinity and FIFO ordering per key once Kafka is wired in the next increments.")
    @PostMapping("/simulate-sequence")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<BaggageCheckedInEvent> simulateCheckInSequence(
            @Valid @RequestBody BatchCheckInSimulationRequest request) {
        return checkInService.registerBatchCheckIn(request);
    }
}
