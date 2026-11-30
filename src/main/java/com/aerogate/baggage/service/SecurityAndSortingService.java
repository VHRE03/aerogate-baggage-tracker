package com.aerogate.baggage.service;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aerogate.baggage.dto.SecurityScanRequest;
import com.aerogate.baggage.dto.SortingRequest;
import com.aerogate.baggage.entity.BaggageAuditLogEntity;
import com.aerogate.baggage.entity.BaggageEntity;
import com.aerogate.baggage.event.BaggageSecurityScannedEvent;
import com.aerogate.baggage.event.BaggageSortedEvent;
import com.aerogate.baggage.repository.BaggageAuditLogRepository;
import com.aerogate.baggage.repository.BaggageRepository;

/**
 * Security checkpoint and sorting facility operations: records X-ray scans and
 * conveyor-belt routing decisions in H2 and builds the corresponding event
 * contracts for the Kafka pipeline.
 */
@Service
public class SecurityAndSortingService {

    private static final Logger log = LoggerFactory.getLogger(SecurityAndSortingService.class);

    private final BaggageRepository baggageRepository;
    private final BaggageAuditLogRepository baggageAuditLogRepository;

    public SecurityAndSortingService(BaggageRepository baggageRepository,
                                     BaggageAuditLogRepository baggageAuditLogRepository) {
        this.baggageRepository = baggageRepository;
        this.baggageAuditLogRepository = baggageAuditLogRepository;
    }

    /**
     * Records the outcome of a security X-ray scan in H2. A {@code CLEARED} scan
     * moves the bag to {@code SECURITY_CLEARED}; {@code MANUAL_INSPECTION} sends it
     * to manual inspection and {@code REJECTED} marks it as {@code SECURITY_REJECTED}.
     */
    @Transactional
    public BaggageSecurityScannedEvent registerSecurityScan(String terminalId, String operatorId,
                                                            SecurityScanRequest request) {
        Instant occurredAt = Instant.now();
        BaggageEntity baggage = findBaggageOrThrow(request.bagTagId());
        assertFlightMatches(baggage, request.flightNumber());

        String newStage = switch (request.scanStatus()) {
            case "CLEARED" -> "SECURITY_CLEARED";
            case "MANUAL_INSPECTION" -> "MANUAL_INSPECTION";
            case "REJECTED" -> "SECURITY_REJECTED";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported scanStatus: " + request.scanStatus());
        };

        baggage.setCurrentStage(newStage);
        baggage.setLastLocation("Security Checkpoint - X-Ray Machine " + request.xrayMachineId());
        baggage.setLastUpdatedAt(occurredAt);
        baggageRepository.save(baggage);

        baggageAuditLogRepository.save(new BaggageAuditLogEntity(
                request.bagTagId(),
                newStage,
                "Security scan %s on X-ray machine %s (terminal %s, operator %s)".formatted(
                        request.scanStatus(), request.xrayMachineId(), terminalId, operatorId),
                occurredAt));

        BaggageSecurityScannedEvent event = new BaggageSecurityScannedEvent(
                UUID.randomUUID().toString(),
                request.bagTagId(),
                request.flightNumber(),
                request.scanStatus(),
                request.xrayMachineId(),
                request.inspectorNotes(),
                occurredAt);

        log.info("Security scan {} recorded for bag {} by operator {} (terminal {})",
                request.scanStatus(), request.bagTagId(), operatorId, terminalId);

        // TODO [Kafka Inc 7]: Publish BaggageSecurityScannedEvent via SecurityAndSortingProducer
        //  to KafkaTopics.BAGGAGE_SECURITY_SCANS with headers X-Terminal-Id and X-Operator-Id.

        return event;
    }

    /**
     * Records a routing decision of the sorting facility in H2. {@code ROUTED_TO_GATE}
     * and {@code REROUTED} move the bag to {@code SORTED}; {@code UNREADABLE_TAG}
     * raises a {@code SORTING_EXCEPTION} so operations can intervene.
     */
    @Transactional
    public BaggageSortedEvent routeBaggage(String terminalId, SortingRequest request) {
        Instant occurredAt = Instant.now();
        BaggageEntity baggage = findBaggageOrThrow(request.bagTagId());
        assertFlightMatches(baggage, request.flightNumber());

        String newStage = switch (request.routingStatus()) {
            case "ROUTED_TO_GATE", "REROUTED" -> "SORTED";
            case "UNREADABLE_TAG" -> "SORTING_EXCEPTION";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported routingStatus: " + request.routingStatus());
        };

        baggage.setCurrentStage(newStage);
        baggage.setLastLocation("Sorting Facility - Conveyor Belt " + request.conveyorBeltId()
                + " -> Gate " + request.assignedGate());
        baggage.setLastUpdatedAt(occurredAt);
        baggageRepository.save(baggage);

        baggageAuditLogRepository.save(new BaggageAuditLogEntity(
                request.bagTagId(),
                newStage,
                "Routing %s on conveyor belt %s towards gate %s (terminal %s)".formatted(
                        request.routingStatus(), request.conveyorBeltId(), request.assignedGate(), terminalId),
                occurredAt));

        BaggageSortedEvent event = new BaggageSortedEvent(
                UUID.randomUUID().toString(),
                request.bagTagId(),
                request.flightNumber(),
                request.conveyorBeltId(),
                request.assignedGate(),
                request.routingStatus(),
                occurredAt);

        log.info("Routing {} recorded for bag {} on belt {}",
                request.routingStatus(), request.bagTagId(), request.conveyorBeltId());

        // TODO [Kafka Inc 7]: Publish BaggageSortedEvent via SecurityAndSortingProducer
        //  to KafkaTopics.BAGGAGE_SORTING with header X-Terminal-Id.

        return event;
    }

    private BaggageEntity findBaggageOrThrow(String bagTagId) {
        return baggageRepository.findById(bagTagId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Baggage %s not found. Check the bag in first.".formatted(bagTagId)));
    }

    private void assertFlightMatches(BaggageEntity baggage, String flightNumber) {
        if (!baggage.getFlightNumber().equals(flightNumber)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Baggage %s is registered for flight %s, not for %s".formatted(
                            baggage.getBagTagId(), baggage.getFlightNumber(), flightNumber));
        }
    }
}
