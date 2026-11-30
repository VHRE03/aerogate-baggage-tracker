package com.aerogate.baggage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Active flight registered in the AeroGate system.
 *
 * <p>The assigned gate and the arrival carousel are operational attributes that can
 * change at runtime through flight operational alerts (e.g. {@code GATE_CHANGE}).</p>
 */
@Entity
@Table(name = "flights")
public class FlightEntity {

    /** IATA-style flight number, e.g. AG-402. Primary key. */
    @Id
    @Column(name = "flight_number", nullable = false, length = 10)
    private String flightNumber;

    /** IATA 3-letter destination airport code, e.g. MAD. */
    @Column(name = "destination_airport", nullable = false, length = 3)
    private String destinationAirport;

    /** Departure gate currently assigned to the flight, e.g. B12. */
    @Column(name = "assigned_gate", length = 8)
    private String assignedGate;

    /** Arrival carousel assigned for baggage delivery, e.g. C-01. */
    @Column(name = "arrival_carousel", length = 8)
    private String arrivalCarousel;

    /** Operational status, e.g. ACTIVE. */
    @Column(nullable = false, length = 20)
    private String status;

    public FlightEntity() {
        // Required by JPA.
    }

    public FlightEntity(String flightNumber, String destinationAirport,
                        String assignedGate, String arrivalCarousel, String status) {
        this.flightNumber = flightNumber;
        this.destinationAirport = destinationAirport;
        this.assignedGate = assignedGate;
        this.arrivalCarousel = arrivalCarousel;
        this.status = status;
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

    public String getAssignedGate() {
        return assignedGate;
    }

    public void setAssignedGate(String assignedGate) {
        this.assignedGate = assignedGate;
    }

    public String getArrivalCarousel() {
        return arrivalCarousel;
    }

    public void setArrivalCarousel(String arrivalCarousel) {
        this.arrivalCarousel = arrivalCarousel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
