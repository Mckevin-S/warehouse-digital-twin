package com.mckevin.warehousetwin.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "scenario")
class ScenarioEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 80, unique = true)
    private String name;

    @Column(nullable = false, length = 500)
    private String description;

    /** Paramètres sérialisés en JSON. */
    @Column(name = "parameters", nullable = false, columnDefinition = "text")
    private String parametersJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ScenarioEntity() {
    }

    ScenarioEntity(UUID id, String name, String description, String parametersJson, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.parametersJson = parametersJson;
        this.createdAt = createdAt;
    }

    UUID getId() { return id; }
    String getName() { return name; }
    String getDescription() { return description; }
    String getParametersJson() { return parametersJson; }
    Instant getCreatedAt() { return createdAt; }
}
