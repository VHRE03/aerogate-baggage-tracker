package com.aerogate.baggage.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aerogate.baggage.entity.BaggageEntity;

/**
 * Persistence for {@link BaggageEntity}. The primary key is the baggage tag id,
 * so standard {@code findById} / {@code existsById} work with bag tag ids.
 */
public interface BaggageRepository extends JpaRepository<BaggageEntity, String> {

    List<BaggageEntity> findByFlightNumber(String flightNumber);

    List<BaggageEntity> findByCurrentStage(String currentStage);

    List<BaggageEntity> findByFlightNumberAndCurrentStage(String flightNumber, String currentStage);
}
