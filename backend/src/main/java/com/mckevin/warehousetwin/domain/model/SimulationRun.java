package com.mckevin.warehousetwin.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Une exécution de scénario. Elle garde une copie des paramètres utilisés : modifier le scénario ensuite
 * ne change pas un résultat déjà obtenu. Supprimer le scénario supprime ses exécutions.
 */
public record SimulationRun(UUID id, UUID scenarioId, String scenarioName, ScenarioParameters parameters,
                            SimulationResult result, Instant executedAt, long computeMillis) {

    public SimulationRun {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(scenarioId, "scenarioId");
        Objects.requireNonNull(parameters, "parameters");
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(executedAt, "executedAt");
    }
}
