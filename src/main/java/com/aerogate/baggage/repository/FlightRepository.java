package com.aerogate.baggage.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aerogate.baggage.entity.FlightEntity;

/**
 * Persistence for {@link FlightEntity}. The primary key is the flight number,
 * so standard {@code findById} / {@code existsById} work with flight numbers.
 */
public interface FlightRepository extends JpaRepository<FlightEntity, String> {

    List<FlightEntity> findByStatus(String status);

    List<FlightEntity> findByDestinationAirport(String destinationAirport);
}
