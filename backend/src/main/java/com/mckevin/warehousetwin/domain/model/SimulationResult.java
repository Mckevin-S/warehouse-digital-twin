package com.mckevin.warehousetwin.domain.model;

import java.util.List;

/** Résultat complet d'une exécution : indicateurs, courbe d'état et nombre d'événements traités. */
public record SimulationResult(Kpis kpis, List<TimelinePoint> timeline, long processedEvents) {

    public SimulationResult {
        timeline = List.copyOf(timeline);
    }
}
