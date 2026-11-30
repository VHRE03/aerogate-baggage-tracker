package com.aerogate.baggage.service;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aerogate.baggage.dto.FlightAlertRequest;
import com.aerogate.baggage.entity.FlightAlertEntity;
import com.aerogate.baggage.entity.FlightEntity;
import com.aerogate.baggage.event.FlightOperationalAlertEvent;
import com.aerogate.baggage.repository.FlightAlertRepository;
import com.aerogate.baggage.repository.FlightRepository;

/**
 * Flight operations control center: registers operational alerts in H2. When the
 * alert type is {@code GATE_CHANGE}, the assigned gate of the flight is updated so
 * the rest of the baggage pipeline keeps routing towards the correct gate.
 */
@Service
public class FlightOperationsService {

    private static final Logger log = LoggerFactory.getLogger(FlightOperationsService.class);

    private final FlightRepository flightRepository;
    private final FlightAlertRepository flightAlertRepository;

    public FlightOperationsService(FlightRepository flightRepository,
                                   FlightAlertRepository flightAlertRepository) {
        this.flightRepository = flightRepository;
        this.flightAlertRepository = flightAlertRepository;
    }

    /**
     * Registers an operational alert for a flight and, when {@code alertType} is
     * {@code GATE_CHANGE}, updates the assigned gate in {@code FlightEntity}.
     */
    @Transactional
    public FlightOperationalAlertEvent registerOperationalAlert(String opsCenterCode, FlightAlertRequest request) {
        Instant occurredAt = Instant.now();

        FlightEntity flight = flightRepository.findById(request.flightNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Flight %s is not registered in the system".formatted(request.flightNumber())));

        if ("GATE_CHANGE".equals(request.alertType())) {
            if (request.newGate() == null || request.newGate().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "newGate is mandatory when alertType is GATE_CHANGE");
            }
            flight.setAssignedGate(request.newGate());
            flightRepository.save(flight);
        }

        String alertId = "ALT-" + UUID.randomUUID();
        FlightAlertEntity alert = new FlightAlertEntity(
                alertId,
                request.flightNumber(),
                request.alertType(),
                request.previousGate(),
                request.newGate(),
                request.reason(),
                occurredAt);
        flightAlertRepository.save(alert);

        FlightOperationalAlertEvent event = new FlightOperationalAlertEvent(
                alertId,
                request.flightNumber(),
                request.alertType(),
                request.previousGate(),
                request.newGate(),
                request.reason(),
                occurredAt);

        log.info("Operational alert {} ({}) recorded for flight {} by ops center {}",
                alertId, request.alertType(), request.flightNumber(), opsCenterCode);

        // TODO [Kafka Inc 7]: Publish FlightOperationalAlertEvent via FlightOperationsProducer
        //  to KafkaTopics.FLIGHT_OPERATIONAL_ALERTS with header X-Ops-Center (key: flightNumber).

        return event;
    }
}
