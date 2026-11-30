package com.aerogate.baggage.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aerogate.baggage.entity.BaggageAuditLogEntity;

/**
 * Append-only persistence for {@link BaggageAuditLogEntity}. New entries are only
 * written, never updated, so the queries return the full chronological trail.
 */
public interface BaggageAuditLogRepository extends JpaRepository<BaggageAuditLogEntity, Long> {

    /** Complete chronological history of one bag, oldest entry first. */
    List<BaggageAuditLogEntity> findByBagTagIdOrderByRecordedAtAsc(String bagTagId);

    /** Most recent entries of one bag, newest first (useful for dashboards). */
    List<BaggageAuditLogEntity> findTop20ByBagTagIdOrderByRecordedAtDesc(String bagTagId);
}
