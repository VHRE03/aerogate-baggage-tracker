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
import com.aerogate.baggage.dto.ClaimRequest;
import com.aerogate.baggage.dto.LoadingRequest;
import com.aerogate.baggage.event.BaggageClaimedEvent;
import com.aerogate.baggage.event.BaggageLoadedEvent;
import com.aerogate.baggage.service.RampOperationsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Ramp crew REST API: aircraft loading and arrival carousel claim. Persists the
 * operations in H2; in Increment 7 the same operations will publish their events
 * with ramp crew / airport headers.
 */
@RestController
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Ramp Operations", description = "Aircraft loading and arrival claim operations. The returned events will be published to "
        + KafkaTopics.BAGGAGE_LOADING + " and " + KafkaTopics.BAGGAGE_CLAIM + " in Kafka Increment 7.")
public class RampOperationsController {

    private final RampOperationsService rampOperationsService;

    public RampOperationsController(RampOperationsService rampOperationsService) {
        this.rampOperationsService = rampOperationsService;
    }

    @Operation(summary = "Record a cargo loading / offloading operation",
            description = "Updates the bag stage in H2 (LOADED_AIRCRAFT or OFFLOADED_AIRCRAFT) and returns the BaggageLoadedEvent contract. "
                    + "TODO [Kafka Inc 7]: the event will be published with headers X-Ramp-Crew-Id and X-Airport-Code.")
    @PostMapping(path = "/api/v1/ramp/loading", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public BaggageLoadedEvent recordLoading(
            @RequestHeader(value = "X-Ramp-Crew-Id", defaultValue = "CREW-A1") String rampCrewId,
            @Valid @RequestBody LoadingRequest request) {
        return rampOperationsService.registerLoading(rampCrewId, request);
    }

    @Operation(summary = "Record baggage delivery / pick-up at the arrival carousel",
            description = "Updates the bag stage in H2 (ON_CAROUSEL, then CLAIMED or CLAIMED_BY_PASSENGER) and returns the BaggageClaimedEvent contract. "
                    + "TODO [Kafka Inc 7]: the event will be published with headers X-Ramp-Crew-Id and X-Airport-Code.")
    @PostMapping(path = "/api/v1/ramp/claim", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public BaggageClaimedEvent recordClaim(
            @RequestHeader(value = "X-Airport-Code", defaultValue = "MAD") String airportCode,
            @Valid @RequestBody ClaimRequest request) {
        return rampOperationsService.registerClaim(airportCode, request);
    }
}
