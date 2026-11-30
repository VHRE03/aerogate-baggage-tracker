package com.aerogate.baggage.service;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aerogate.baggage.dto.ClaimRequest;
import com.aerogate.baggage.dto.LoadingRequest;
import com.aerogate.baggage.entity.BaggageAuditLogEntity;
import com.aerogate.baggage.entity.BaggageEntity;
import com.aerogate.baggage.event.BaggageClaimedEvent;
import com.aerogate.baggage.event.BaggageLoadedEvent;
import com.aerogate.baggage.repository.BaggageAuditLogRepository;
import com.aerogate.baggage.repository.BaggageRepository;

/**
 * Ramp crew operations: loading into / offloading from the aircraft cargo hold and
 * delivery at the arrival carousel, persisted in H2, plus the event contracts for
 * the Kafka pipeline.
 */
@Service
public class RampOperationsService {

    private static final Logger log = LoggerFactory.getLogger(RampOperationsService.class);

    private final BaggageRepository baggageRepository;
    private final BaggageAuditLogRepository baggageAuditLogRepository;

    public RampOperationsService(BaggageRepository baggageRepository,
                                 BaggageAuditLogRepository baggageAuditLogRepository) {
        this.baggageRepository = baggageRepository;
        this.baggageAuditLogRepository = baggageAuditLogRepository;
    }

    /**
     * Records a loading ({@code LOADED}) or offloading ({@code OFFLOADED}) operation
     * of a bag into / from the aircraft cargo hold.
     */
    @Transactional
    public BaggageLoadedEvent registerLoading(String rampCrewId, LoadingRequest request) {
        Instant occurredAt = Instant.now();
        BaggageEntity baggage = findBaggageOrThrow(request.bagTagId());
        assertFlightMatches(baggage, request.flightNumber());

        String newStage = switch (request.action()) {
            case "LOADED" -> "LOADED_AIRCRAFT";
            case "OFFLOADED" -> "OFFLOADED_AIRCRAFT";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported action: " + request.action());
        };

        baggage.setCurrentStage(newStage);
        baggage.setLastLocation("Aircraft %s - Cargo Hold %s".formatted(
                request.aircraftRegistration(), request.cargoHoldSection()));
        baggage.setLastUpdatedAt(occurredAt);
        baggageRepository.save(baggage);

        baggageAuditLogRepository.save(new BaggageAuditLogEntity(
                request.bagTagId(),
                newStage,
                "Baggage %s aircraft %s, cargo hold %s (ramp crew %s)".formatted(
                        request.action().equalsIgnoreCase("LOADED") ? "loaded into" : "offloaded from",
                        request.aircraftRegistration(),
                        request.cargoHoldSection(),
                        rampCrewId),
                occurredAt));

        BaggageLoadedEvent event = new BaggageLoadedEvent(
                UUID.randomUUID().toString(),
                request.bagTagId(),
                request.flightNumber(),
                request.aircraftRegistration(),
                request.cargoHoldSection(),
                request.action(),
                occurredAt);

        log.info("Ramp action {} recorded for bag {} by crew {}", request.action(), request.bagTagId(), rampCrewId);

        // TODO [Kafka Inc 7]: Publish BaggageLoadedEvent via RampOperationsProducer
        //  to KafkaTopics.BAGGAGE_LOADING with header X-Ramp-Crew-Id.

        return event;
    }

    /**
     * Records baggage delivery at the arrival carousel: {@code ON_CAROUSEL} when the
     * bag is delivered, {@code CLAIMED_BY_PASSENGER} when the passenger picks it up.
     */
    @Transactional
    public BaggageClaimedEvent registerClaim(String airportCode, ClaimRequest request) {
        Instant occurredAt = Instant.now();
        BaggageEntity baggage = findBaggageOrThrow(request.bagTagId());
        assertFlightMatches(baggage, request.flightNumber());

        String newStage = switch (request.claimStatus()) {
            case "ON_CAROUSEL" -> "ON_CAROUSEL";
            case "CLAIMED", "CLAIMED_BY_PASSENGER" -> "CLAIMED_BY_PASSENGER";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported claimStatus: " + request.claimStatus());
        };

        baggage.setCurrentStage(newStage);
        baggage.setLastLocation("Arrival Carousel %s (%s)".formatted(request.arrivalCarousel(), airportCode));
        baggage.setLastUpdatedAt(occurredAt);
        baggageRepository.save(baggage);

        baggageAuditLogRepository.save(new BaggageAuditLogEntity(
                request.bagTagId(),
                newStage,
                "Baggage %s arrival carousel %s (%s)".formatted(
                        request.claimStatus().equalsIgnoreCase("ON_CAROUSEL") ? "delivered to" : "picked up from",
                        request.arrivalCarousel(),
                        airportCode),
                occurredAt));

        BaggageClaimedEvent event = new BaggageClaimedEvent(
                UUID.randomUUID().toString(),
                request.bagTagId(),
                request.flightNumber(),
                request.arrivalCarousel(),
                request.claimStatus(),
                occurredAt);

        log.info("Claim action {} recorded for bag {} at airport {}",
                request.claimStatus(), request.bagTagId(), airportCode);

        // TODO [Kafka Inc 7]: Publish BaggageClaimedEvent via RampOperationsProducer
        //  to KafkaTopics.BAGGAGE_CLAIM with header X-Airport-Code.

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
