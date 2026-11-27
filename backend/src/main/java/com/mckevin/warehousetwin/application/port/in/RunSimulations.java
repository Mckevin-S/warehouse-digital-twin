package com.mckevin.warehousetwin.application.port.in;

import com.mckevin.warehousetwin.domain.model.KpiComparison;
import com.mckevin.warehousetwin.domain.model.SimulationRun;

import java.util.List;
import java.util.UUID;

/** Exécuter un scénario, consulter les exécutions et en comparer deux. */
public interface RunSimulations {

    SimulationRun run(UUID scenarioId);

    List<SimulationRun> runsOf(UUID scenarioId);

    SimulationRun runById(UUID runId);

    List<KpiComparison.Difference> compare(UUID referenceRunId, UUID variantRunId);
}
