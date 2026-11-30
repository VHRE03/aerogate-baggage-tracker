package com.aerogate.baggage.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.aerogate.baggage.config.KafkaTopics;
import com.aerogate.baggage.dto.FlightAlertRequest;
import com.aerogate.baggage.event.FlightOperationalAlertEvent;
import com.aerogate.baggage.service.FlightOperationsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Flight operations REST API: registers operational alerts. A {@code GATE_CHANGE}
 * alert updates the assigned gate of the flight in H2.
 */
@RestController
@RequestMapping(path = "/api/v1/flights", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Flight Operations", description = "Operational alerts for flights (gate changes, delays, ...). The returned event will be published to "
        + KafkaTopics.FLIGHT_OPERATIONAL_ALERTS + " in Kafka Increment 7.")
public class FlightOperationsController {

    private final FlightOperationsService flightOperationsService;

    public FlightOperationsController(FlightOperationsService flightOperationsService) {
        this.flightOperationsService = flightOperationsService;
    }

    @Operation(summary = "Register a flight operational alert",
            description = "Persists the alert in H2 and updates the assigned gate when alertType is GATE_CHANGE. "
                    + "TODO [Kafka Inc 7]: the FlightOperationalAlertEvent will be published to " + KafkaTopics.FLIGHT_OPERATIONAL_ALERTS
                    + " with header X-Ops-Center (key: flightNumber).")
    @PostMapping(path = "/alerts", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public FlightOperationalAlertEvent registerOperationalAlert(
            @RequestHeader(value = "X-Ops-Center", defaultValue = "COCC-MAIN") String opsCenterCode,
            @Valid @RequestBody FlightAlertRequest request) {
        return flightOperationsService.registerOperationalAlert(opsCenterCode, request);
    }
}
