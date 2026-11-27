package com.mckevin.warehousetwin.application.port.out;

import com.mckevin.warehousetwin.domain.model.SimulationRun;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RunRepository {

    SimulationRun save(SimulationRun run);

    Optional<SimulationRun> findById(UUID id);

    /** Les exécutions d'un scénario, de la plus récente à la plus ancienne. */
    List<SimulationRun> findByScenarioId(UUID scenarioId);
}
