package com.mckevin.warehousetwin.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "simulation_run")
class RunEntity {

    @Id
    private UUID id;

    @Column(name = "scenario_id", nullable = false)
    private UUID scenarioId;

    @Column(name = "scenario_name", nullable = false, length = 80)
    private String scenarioName;

    @Column(name = "parameters", nullable = false, columnDefinition = "text")
    private String parametersJson;

    @Column(name = "kpis", nullable = false, columnDefinition = "text")
    private String kpisJson;

    @Column(name = "timeline", nullable = false, columnDefinition = "text")
    private String timelineJson;

    @Column(name = "processed_events", nullable = false)
    private long processedEvents;

    @Column(name = "executed_at", nullable = false)
    private Instant executedAt;

    @Column(name = "compute_millis", nullable = false)
    private long computeMillis;

    protected RunEntity() {
    }

    RunEntity(UUID id, UUID scenarioId, String scenarioName, String parametersJson, String kpisJson,
              String timelineJson, long processedEvents, Instant executedAt, long computeMillis) {
        this.id = id;
        this.scenarioId = scenarioId;
        this.scenarioName = scenarioName;
        this.parametersJson = parametersJson;
        this.kpisJson = kpisJson;
        this.timelineJson = timelineJson;
        this.processedEvents = processedEvents;
        this.executedAt = executedAt;
        this.computeMillis = computeMillis;
    }

    UUID getId() { return id; }
    UUID getScenarioId() { return scenarioId; }
    String getScenarioName() { return scenarioName; }
    String getParametersJson() { return parametersJson; }
    String getKpisJson() { return kpisJson; }
    String getTimelineJson() { return timelineJson; }
    long getProcessedEvents() { return processedEvents; }
    Instant getExecutedAt() { return executedAt; }
    long getComputeMillis() { return computeMillis; }
}
