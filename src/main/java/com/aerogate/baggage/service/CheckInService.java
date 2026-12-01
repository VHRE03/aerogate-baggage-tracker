package com.aerogate.baggage.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.aerogate.baggage.producer.CheckInProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aerogate.baggage.dto.BatchCheckInSimulationRequest;
import com.aerogate.baggage.dto.CheckInRequest;
import com.aerogate.baggage.entity.BaggageAuditLogEntity;
import com.aerogate.baggage.entity.BaggageEntity;
import com.aerogate.baggage.entity.FlightEntity;
import com.aerogate.baggage.event.BaggageCheckedInEvent;
import com.aerogate.baggage.repository.BaggageAuditLogRepository;
import com.aerogate.baggage.repository.BaggageRepository;
import com.aerogate.baggage.repository.FlightRepository;

/**
 * Check-in counter operations: registers or updates baggage in H2 and builds the
 * {@link BaggageCheckedInEvent} contract that will feed the Kafka pipeline.
 */
@Service
public class CheckInService {

    private static final Logger log = LoggerFactory.getLogger(CheckInService.class);

    private final BaggageRepository baggageRepository;
    private final BaggageAuditLogRepository baggageAuditLogRepository;
    private final FlightRepository flightRepository;

    // Productor encargado de publicar de forma asíncrona los eventos de check-in en Kafka
    private final CheckInProducer checkInProducer;

    // Inyección por constructor: garantiza que el productor sea inmutable y obligatorio al arrancar
    public CheckInService(
            BaggageRepository baggageRepository,
            BaggageAuditLogRepository baggageAuditLogRepository,
            FlightRepository flightRepository,
            CheckInProducer checkInProducer
    ) {
        this.baggageRepository = baggageRepository;
        this.baggageAuditLogRepository = baggageAuditLogRepository;
        this.flightRepository = flightRepository;
        this.checkInProducer = checkInProducer;
    }

    /**
     * Registers (or updates) one bag in H2, appends the first audit-log entry and
     * returns the {@link BaggageCheckedInEvent} that the REST layer answers with
     * HTTP 202 Accepted.
     */
    @Transactional
    public BaggageCheckedInEvent registerCheckIn(CheckInRequest request) {
        FlightEntity flight = flightRepository.findById(request.flightNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Flight %s is not registered in the system".formatted(request.flightNumber())));

        Instant occurredAt = Instant.now();

        BaggageEntity baggage = baggageRepository.findById(request.bagTagId()).orElseGet(BaggageEntity::new);
        baggage.setBagTagId(request.bagTagId());
        baggage.setPassengerName(request.passengerName());
        baggage.setFlightNumber(request.flightNumber());
        baggage.setDestinationAirport(request.destinationAirport());
        baggage.setWeightKg(request.weightKg());
        baggage.setCurrentStage("CHECKED_IN");
        baggage.setLastLocation("Check-in Counter " + request.checkInCounter());
        baggage.setLastUpdatedAt(occurredAt);
        baggageRepository.save(baggage);

        baggageAuditLogRepository.save(new BaggageAuditLogEntity(
                request.bagTagId(),
                "CHECKED_IN",
                "Checked in at counter %s for flight %s (%s)".formatted(
                        request.checkInCounter(), request.flightNumber(), flight.getDestinationAirport()),
                occurredAt));

        BaggageCheckedInEvent event = new BaggageCheckedInEvent(
                UUID.randomUUID().toString(),
                request.bagTagId(),
                request.passengerName(),
                request.flightNumber(),
                request.destinationAirport(),
                request.weightKg(),
                request.checkInCounter(),
                occurredAt);

        log.info("Check-in processed for bag {} on flight {}", request.bagTagId(), request.flightNumber());

        // TODO [Kafka Inc 4 / Inc 6]: Publish BaggageCheckedInEvent via CheckInProducer
        //  to KafkaTopics.BAGGAGE_CHECKIN using bagTagId as key (same-partition ordering per bag).

        // Publica el evento en Kafka usando bagTagId como clave de partición para que todos los
        // eventos de una misma maleta vayan a la misma partición y conserven su orden cronológico
        checkInProducer.publish(event.bagTagId(), event);

        return event;
    }

    /**
     * Processes a whole check-in batch for one flight, preserving the order of the
     * submitted sequence. In the Kafka increments, all events of this batch share the
     * same key domain, which makes it ideal to demonstrate partition affinity and FIFO
     * ordering per key.
     */
    @Transactional
    public List<BaggageCheckedInEvent> registerBatchCheckIn(BatchCheckInSimulationRequest request) {
        FlightEntity flight = flightRepository.findById(request.flightNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Flight %s is not registered in the system".formatted(request.flightNumber())));

        List<BaggageCheckedInEvent> events = new ArrayList<>();
        int sequence = 1;
        for (String bagTagId : request.bagTagSequence()) {
            CheckInRequest simulatedRequest = new CheckInRequest(
                    bagTagId,
                    "Simulated Passenger %d".formatted(sequence),
                    request.flightNumber(),
                    flight.getDestinationAirport(),
                    15.0 + (sequence % 10),
                    "SIM-COUNTER");
            events.add(registerCheckIn(simulatedRequest));
            sequence++;
        }
        return events;
    }
}
