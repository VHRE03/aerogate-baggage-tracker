package com.aerogate.baggage.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aerogate.baggage.entity.FlightAlertEntity;

/**
 * Persistence for {@link FlightAlertEntity} (operational alerts such as gate changes).
 */
public interface FlightAlertRepository extends JpaRepository<FlightAlertEntity, Long> {

    List<FlightAlertEntity> findByFlightNumberOrderByOccurredAtDesc(String flightNumber);

    List<FlightAlertEntity> findAllByOrderByOccurredAtDesc();

    List<FlightAlertEntity> findByAlertType(String alertType);
}
