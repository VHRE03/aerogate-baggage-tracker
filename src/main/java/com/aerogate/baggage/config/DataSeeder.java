package com.aerogate.baggage.config;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.aerogate.baggage.entity.BaggageAuditLogEntity;
import com.aerogate.baggage.entity.BaggageEntity;
import com.aerogate.baggage.entity.FlightEntity;
import com.aerogate.baggage.repository.BaggageAuditLogRepository;
import com.aerogate.baggage.repository.BaggageRepository;
import com.aerogate.baggage.repository.FlightRepository;

/**
 * Seeds the in-memory H2 database with a consistent demo scenario on every start:
 *
 * <ul>
 *   <li>3 active flights: AG-402 (MAD), AG-505 (LHR) and AG-709 (JFK).</li>
 *   <li>5 pieces of baggage in {@code CHECKED_IN} stage: BAG-9001, BAG-1001, BAG-1002,
 *       BAG-1003 and BAG-7777, each one with its first audit-log entry.</li>
 * </ul>
 *
 * <p>Seeding is idempotent (nothing is inserted if the row already exists), so the
 * application can be restarted safely at any time.</p>
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final FlightRepository flightRepository;
    private final BaggageRepository baggageRepository;
    private final BaggageAuditLogRepository baggageAuditLogRepository;

    public DataSeeder(FlightRepository flightRepository,
                      BaggageRepository baggageRepository,
                      BaggageAuditLogRepository baggageAuditLogRepository) {
        this.flightRepository = flightRepository;
        this.baggageRepository = baggageRepository;
        this.baggageAuditLogRepository = baggageAuditLogRepository;
    }

    @Override
    public void run(String... args) {
        seedFlights();
        seedBaggage();
    }

    private void seedFlights() {
        upsertFlightIfAbsent("AG-402", "MAD", "B12", "C-01");
        upsertFlightIfAbsent("AG-505", "LHR", "A04", "C-03");
        upsertFlightIfAbsent("AG-709", "JFK", "C19", "C-05");
    }

    private void upsertFlightIfAbsent(String flightNumber, String destinationAirport,
                                      String assignedGate, String arrivalCarousel) {
        if (flightRepository.existsById(flightNumber)) {
            return;
        }
        FlightEntity flight = new FlightEntity();
        flight.setFlightNumber(flightNumber);
        flight.setDestinationAirport(destinationAirport);
        flight.setAssignedGate(assignedGate);
        flight.setArrivalCarousel(arrivalCarousel);
        flight.setStatus("ACTIVE");
        flightRepository.save(flight);
        log.info("Seeded flight {} to {} at gate {}", flightNumber, destinationAirport, assignedGate);
    }

    private void seedBaggage() {
        Instant seededAt = Instant.now();

        upsertBaggageIfAbsent("BAG-9001", "Alice Johnson", "AG-402", 23.5, seededAt);
        upsertBaggageIfAbsent("BAG-1001", "Bruno Costa", "AG-505", 18.2, seededAt);
        upsertBaggageIfAbsent("BAG-1002", "Chloe Martin", "AG-505", 21.0, seededAt);
        upsertBaggageIfAbsent("BAG-1003", "David Kim", "AG-709", 25.4, seededAt);
        upsertBaggageIfAbsent("BAG-7777", "Elena Petrova", "AG-402", 12.8, seededAt);
    }

    private void upsertBaggageIfAbsent(String bagTagId, String passengerName,
                                       String flightNumber, double weightKg, Instant occurredAt) {
        if (baggageRepository.existsById(bagTagId)) {
            return;
        }
        String destinationAirport = flightRepository.findById(flightNumber)
                .map(FlightEntity::getDestinationAirport)
                .orElse("XXX");

        BaggageEntity baggage = new BaggageEntity();
        baggage.setBagTagId(bagTagId);
        baggage.setPassengerName(passengerName);
        baggage.setFlightNumber(flightNumber);
        baggage.setDestinationAirport(destinationAirport);
        baggage.setWeightKg(weightKg);
        baggage.setCurrentStage("CHECKED_IN");
        baggage.setLastLocation("Check-in Counter (seed data)");
        baggage.setLastUpdatedAt(occurredAt);
        baggageRepository.save(baggage);

        baggageAuditLogRepository.save(new BaggageAuditLogEntity(
                bagTagId,
                "CHECKED_IN",
                "Initial check-in created by DataSeeder for flight " + flightNumber,
                occurredAt));

        log.info("Seeded baggage {} for passenger {} on flight {}", bagTagId, passengerName, flightNumber);
    }
}
