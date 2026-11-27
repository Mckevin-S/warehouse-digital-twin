package com.mckevin.warehousetwin.application;

import com.mckevin.warehousetwin.application.port.in.RunSimulations;
import com.mckevin.warehousetwin.application.port.out.RunRepository;
import com.mckevin.warehousetwin.application.port.out.ScenarioRepository;
import com.mckevin.warehousetwin.domain.model.KpiComparison;
import com.mckevin.warehousetwin.domain.model.NotFoundException;
import com.mckevin.warehousetwin.domain.model.Scenario;
import com.mckevin.warehousetwin.domain.model.SimulationResult;
import com.mckevin.warehousetwin.domain.model.SimulationRun;
import com.mckevin.warehousetwin.domain.model.WarehouseSimulation;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class SimulationService implements RunSimulations {

    private final ScenarioRepository scenarios;
    private final RunRepository runs;
    private final Clock clock;
    private final Supplier<UUID> ids;

    public SimulationService(ScenarioRepository scenarios, RunRepository runs, Clock clock, Supplier<UUID> ids) {
        this.scenarios = scenarios;
        this.runs = runs;
        this.clock = clock;
        this.ids = ids;
    }

    @Override
    public SimulationRun run(UUID scenarioId) {
        Scenario scenario = scenarios.findById(scenarioId).orElseThrow(() -> new NotFoundException("Scénario", scenarioId));
        long start = System.nanoTime();
        SimulationResult result = WarehouseSimulation.run(scenario.parameters());
        long computeMillis = (System.nanoTime() - start) / 1_000_000;
        return runs.save(new SimulationRun(ids.get(), scenario.id(), scenario.name(), scenario.parameters(), result,
                clock.instant(), computeMillis));
    }

    @Override
    public List<SimulationRun> runsOf(UUID scenarioId) {
        if (scenarios.findById(scenarioId).isEmpty()) {
            throw new NotFoundException("Scénario", scenarioId);
        }
        return runs.findByScenarioId(scenarioId);
    }

    @Override
    public SimulationRun runById(UUID runId) {
        return runs.findById(runId).orElseThrow(() -> new NotFoundException("Exécution", runId));
    }

    @Override
    public List<KpiComparison.Difference> compare(UUID referenceRunId, UUID variantRunId) {
        return KpiComparison.compare(runById(referenceRunId).result().kpis(), runById(variantRunId).result().kpis());
    }
}
