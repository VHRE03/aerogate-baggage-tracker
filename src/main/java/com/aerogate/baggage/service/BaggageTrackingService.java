package com.aerogate.baggage.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aerogate.baggage.dto.BaggageAuditLogResponseDTO;
import com.aerogate.baggage.dto.BaggageHistoryResponse;
import com.aerogate.baggage.dto.BaggageResponseDTO;
import com.aerogate.baggage.dto.FlightAlertResponseDTO;
import com.aerogate.baggage.dto.FlightResponseDTO;
import com.aerogate.baggage.entity.BaggageAuditLogEntity;
import com.aerogate.baggage.entity.BaggageEntity;
import com.aerogate.baggage.entity.FlightAlertEntity;
import com.aerogate.baggage.entity.FlightEntity;
import com.aerogate.baggage.repository.BaggageAuditLogRepository;
import com.aerogate.baggage.repository.BaggageRepository;
import com.aerogate.baggage.repository.FlightAlertRepository;
import com.aerogate.baggage.repository.FlightRepository;

/**
 * Read-side queries of the tracking domain: current baggage states, the complete
 * chronological history per bag, active flights and emitted operational alerts.
 */
@Service
@Transactional(readOnly = true)
public class BaggageTrackingService {

    private final BaggageRepository baggageRepository;
    private final BaggageAuditLogRepository baggageAuditLogRepository;
    private final FlightRepository flightRepository;
    private final FlightAlertRepository flightAlertRepository;

    public BaggageTrackingService(BaggageRepository baggageRepository,
                                  BaggageAuditLogRepository baggageAuditLogRepository,
                                  FlightRepository flightRepository,
                                  FlightAlertRepository flightAlertRepository) {
        this.baggageRepository = baggageRepository;
        this.baggageAuditLogRepository = baggageAuditLogRepository;
        this.flightRepository = flightRepository;
        this.flightAlertRepository = flightAlertRepository;
    }

    public List<BaggageResponseDTO> getAllBaggage() {
        return baggageRepository.findAll().stream()
                .map(this::toBaggageResponse)
                .toList();
    }

    public List<BaggageResponseDTO> getBaggageByFlight(String flightNumber) {
        return baggageRepository.findByFlightNumber(flightNumber).stream()
                .map(this::toBaggageResponse)
                .toList();
    }

    /**
     * Returns the complete chronological trace of one bag, from its first recorded
     * event to the last one.
     */
    public BaggageHistoryResponse getBaggageHistory(String bagTagId) {
        BaggageEntity baggage = baggageRepository.findById(bagTagId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Baggage %s not found".formatted(bagTagId)));

        List<BaggageAuditLogResponseDTO> auditTrail = baggageAuditLogRepository
                .findByBagTagIdOrderByRecordedAtAsc(bagTagId).stream()
                .map(this::toAuditLogResponse)
                .toList();

        return new BaggageHistoryResponse(bagTagId, baggage.getCurrentStage(), auditTrail);
    }

    public List<FlightResponseDTO> getActiveFlights() {
        return flightRepository.findByStatus("ACTIVE").stream()
                .map(this::toFlightResponse)
                .toList();
    }

    public List<FlightAlertResponseDTO> getOperationalAlerts() {
        return flightAlertRepository.findAllByOrderByOccurredAtDesc().stream()
                .map(this::toFlightAlertResponse)
                .toList();
    }

    private BaggageResponseDTO toBaggageResponse(BaggageEntity baggage) {
        return new BaggageResponseDTO(
                baggage.getBagTagId(),
                baggage.getPassengerName(),
                baggage.getFlightNumber(),
                baggage.getDestinationAirport(),
                baggage.getWeightKg(),
                baggage.getCurrentStage(),
                baggage.getLastLocation(),
                baggage.getLastUpdatedAt());
    }

    private BaggageAuditLogResponseDTO toAuditLogResponse(BaggageAuditLogEntity entry) {
        return new BaggageAuditLogResponseDTO(
                entry.getId(),
                entry.getBagTagId(),
                entry.getStage(),
                entry.getDetails(),
                entry.getRecordedAt());
    }

    private FlightResponseDTO toFlightResponse(FlightEntity flight) {
        return new FlightResponseDTO(
                flight.getFlightNumber(),
                flight.getDestinationAirport(),
                flight.getAssignedGate(),
                flight.getArrivalCarousel(),
                flight.getStatus());
    }

    private FlightAlertResponseDTO toFlightAlertResponse(FlightAlertEntity alert) {
        return new FlightAlertResponseDTO(
                alert.getAlertId(),
                alert.getFlightNumber(),
                alert.getAlertType(),
                alert.getPreviousGate(),
                alert.getNewGate(),
                alert.getReason(),
                alert.getOccurredAt());
    }
}
