package com.aerogate.baggage.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Current state of a single piece of baggage.
 *
 * <p>{@code currentStage} follows the physical baggage life cycle:</p>
 *
 * <pre>
 * CHECKED_IN -&gt; SECURITY_CLEARED / MANUAL_INSPECTION / SECURITY_REJECTED
 *            -&gt; SORTED / SORTING_EXCEPTION
 *            -&gt; LOADED_AIRCRAFT / OFFLOADED_AIRCRAFT
 *            -&gt; ON_CAROUSEL -&gt; CLAIMED_BY_PASSENGER
 * </pre>
 */
@Entity
@Table(name = "baggage")
public class BaggageEntity {

    /** Unique baggage tag identifier printed on the sticker, e.g. BAG-9001. Primary key. */
    @Id
    @Column(name = "bag_tag_id", nullable = false, length = 20)
    private String bagTagId;

    @Column(name = "passenger_name", nullable = false, length = 100)
    private String passengerName;

    /** Flight the baggage is checked in for, e.g. AG-402. */
    @Column(name = "flight_number", nullable = false, length = 10)
    private String flightNumber;

    /** IATA 3-letter destination airport code, e.g. MAD. */
    @Column(name = "destination_airport", nullable = false, length = 3)
    private String destinationAirport;

    @Column(name = "weight_kg", nullable = false)
    private double weightKg;

    /** Current life-cycle stage, e.g. CHECKED_IN, SORTED, LOADED_AIRCRAFT. */
    @Column(name = "current_stage", nullable = false, length = 40)
    private String currentStage;

    /** Human-readable description of the last physical location of the bag. */
    @Column(name = "last_location", length = 120)
    private String lastLocation;

    @Column(name = "last_updated_at", nullable = false)
    private Instant lastUpdatedAt;

    public BaggageEntity() {
        // Required by JPA.
    }

    public BaggageEntity(String bagTagId, String passengerName, String flightNumber,
                         String destinationAirport, double weightKg, String currentStage,
                         String lastLocation, Instant lastUpdatedAt) {
        this.bagTagId = bagTagId;
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.destinationAirport = destinationAirport;
        this.weightKg = weightKg;
        this.currentStage = currentStage;
        this.lastLocation = lastLocation;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public String getBagTagId() {
        return bagTagId;
    }

    public void setBagTagId(String bagTagId) {
        this.bagTagId = bagTagId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getDestinationAirport() {
        return destinationAirport;
    }

    public void setDestinationAirport(String destinationAirport) {
        this.destinationAirport = destinationAirport;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
    }

    public String getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(String currentStage) {
        this.currentStage = currentStage;
    }

    public String getLastLocation() {
        return lastLocation;
    }

    public void setLastLocation(String lastLocation) {
        this.lastLocation = lastLocation;
    }

    public Instant getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(Instant lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }
}
