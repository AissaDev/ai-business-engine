package com.aibusinessengine.safeexecution;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "safe_execution_audit")
public class SafeExecutionAuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long planId;
    private String eventType;
    private String actor;
    private Instant occurredAt;
    private String details;

    protected SafeExecutionAuditEntity() {}

    public SafeExecutionAuditEntity(Long planId, String eventType, String actor, String details) {
        this.planId = planId;
        this.eventType = eventType;
        this.actor = actor;
        this.details = details;
        this.occurredAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getPlanId() { return planId; }
    public String getEventType() { return eventType; }
    public String getActor() { return actor; }
    public Instant getOccurredAt() { return occurredAt; }
    public String getDetails() { return details; }
}
