package com.aerogate.baggage.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Append-only audit entry describing every life-cycle transition of a piece of
 * baggage. It is the persistent projection that backs the chronological tracking
 * history endpoint.
 */
@Entity
@Table(name = "baggage_audit_log")
public class BaggageAuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Baggage tag this audit entry belongs to. */
    @Column(name = "bag_tag_id", nullable = false, length = 20)
    private String bagTagId;

    /** Life-cycle stage reached, e.g. CHECKED_IN, SECURITY_CLEARED, SORTED. */
    @Column(nullable = false, length = 40)
    private String stage;

    /** Free-text details about the transition (counter, machine ids, notes, ...). */
    @Column(length = 500)
    private String details;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    public BaggageAuditLogEntity() {
        // Required by JPA.
    }

    public BaggageAuditLogEntity(String bagTagId, String stage, String details, Instant recordedAt) {
        this.bagTagId = bagTagId;
        this.stage = stage;
        this.details = details;
        this.recordedAt = recordedAt;
    }

    public Long getId() {
        return id;
    }

    public String getBagTagId() {
        return bagTagId;
    }

    public void setBagTagId(String bagTagId) {
        this.bagTagId = bagTagId;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(Instant recordedAt) {
        this.recordedAt = recordedAt;
    }
}
