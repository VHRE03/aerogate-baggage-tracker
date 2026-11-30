package com.aerogate.baggage.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aerogate.baggage.dto.BaggageHistoryResponse;
import com.aerogate.baggage.dto.BaggageResponseDTO;
import com.aerogate.baggage.dto.FlightAlertResponseDTO;
import com.aerogate.baggage.dto.FlightResponseDTO;
import com.aerogate.baggage.service.BaggageTrackingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Read-side tracking REST API: current baggage states, full chronological history
 * per bag, active flights and emitted operational alerts.
 */
@RestController
@RequestMapping(path = "/api/v1/tracking", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Tracking", description = "Read-side queries over the baggage and flight life cycle persisted in H2.")
public class BaggageTrackingController {

    private final BaggageTrackingService baggageTrackingService;

    public BaggageTrackingController(BaggageTrackingService baggageTrackingService) {
        this.baggageTrackingService = baggageTrackingService;
    }

    @Operation(summary = "List all baggage with its current state")
    @GetMapping("/baggage")
    public List<BaggageResponseDTO> listBaggage() {
        return baggageTrackingService.getAllBaggage();
    }

    @Operation(summary = "List baggage checked in for one flight")
    @GetMapping(value = "/baggage", params = "flightNumber")
    public List<BaggageResponseDTO> listBaggageByFlight(@RequestParam String flightNumber) {
        return baggageTrackingService.getBaggageByFlight(flightNumber);
    }

    @Operation(summary = "Get the complete chronological history of one bag",
            description = "Returns the current stage plus every audit entry recorded for the bag, ordered from the first event to the last one.")
    @GetMapping("/baggage/{bagTagId}/history")
    public BaggageHistoryResponse getBaggageHistory(@PathVariable String bagTagId) {
        return baggageTrackingService.getBaggageHistory(bagTagId);
    }

    @Operation(summary = "List the active flights")
    @GetMapping("/flights")
    public List<FlightResponseDTO> listFlights() {
        return baggageTrackingService.getActiveFlights();
    }

    @Operation(summary = "List the emitted flight operational alerts")
    @GetMapping("/alerts")
    public List<FlightAlertResponseDTO> listAlerts() {
        return baggageTrackingService.getOperationalAlerts();
    }
}
