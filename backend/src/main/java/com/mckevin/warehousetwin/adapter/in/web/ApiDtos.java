package com.mckevin.warehousetwin.adapter.in.web;

import com.mckevin.warehousetwin.domain.model.Kpis;
import com.mckevin.warehousetwin.domain.model.Scenario;
import com.mckevin.warehousetwin.domain.model.ScenarioParameters;
import com.mckevin.warehousetwin.domain.model.SimulationRun;
import com.mckevin.warehousetwin.domain.model.TimelinePoint;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Réponses de l'API. */
final class ApiDtos {

    private ApiDtos() {
    }

    record ScenarioView(UUID id, String name, String description, ScenarioParameters parameters, Instant createdAt) {
        static ScenarioView of(Scenario s) {
            return new ScenarioView(s.id(), s.name(), s.description(), s.parameters(), s.createdAt());
        }
    }

    /** Résumé d'une exécution, pour les listes. */
    record RunSummary(UUID id, UUID scenarioId, String scenarioName, Instant executedAt, long seed, Kpis kpis) {
        static RunSummary of(SimulationRun r) {
            return new RunSummary(r.id(), r.scenarioId(), r.scenarioName(), r.executedAt(), r.parameters().seed(),
                    r.result().kpis());
        }
    }

    /** Détail complet d'une exécution, avec sa courbe d'état. */
    record RunDetail(UUID id, UUID scenarioId, String scenarioName, Instant executedAt, long computeMillis,
                     long processedEvents, ScenarioParameters parameters, Kpis kpis, List<TimelinePoint> timeline) {
        static RunDetail of(SimulationRun r) {
            return new RunDetail(r.id(), r.scenarioId(), r.scenarioName(), r.executedAt(), r.computeMillis(),
                    r.result().processedEvents(), r.parameters(), r.result().kpis(), r.result().timeline());
        }
    }
}
