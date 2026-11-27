package com.mckevin.warehousetwin.adapter.out.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.mckevin.warehousetwin.application.port.out.RunRepository;
import com.mckevin.warehousetwin.domain.model.Kpis;
import com.mckevin.warehousetwin.domain.model.ScenarioParameters;
import com.mckevin.warehousetwin.domain.model.SimulationResult;
import com.mckevin.warehousetwin.domain.model.SimulationRun;
import com.mckevin.warehousetwin.domain.model.TimelinePoint;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class JpaRunRepository implements RunRepository {

    private static final TypeReference<List<TimelinePoint>> TIMELINE = new TypeReference<>() { };

    private final SpringDataRunRepository runs;
    private final JsonCodec json;

    JpaRunRepository(SpringDataRunRepository runs, JsonCodec json) {
        this.runs = runs;
        this.json = json;
    }

    @Override
    public SimulationRun save(SimulationRun r) {
        runs.save(new RunEntity(r.id(), r.scenarioId(), r.scenarioName(), json.write(r.parameters()),
                json.write(r.result().kpis()), json.write(r.result().timeline()), r.result().processedEvents(),
                r.executedAt(), r.computeMillis()));
        return r;
    }

    @Override
    public Optional<SimulationRun> findById(UUID id) {
        return runs.findById(id).map(this::toDomain);
    }

    @Override
    public List<SimulationRun> findByScenarioId(UUID scenarioId) {
        return runs.findByScenarioIdOrderByExecutedAtDesc(scenarioId).stream().map(this::toDomain).toList();
    }

    private SimulationRun toDomain(RunEntity e) {
        SimulationResult result = new SimulationResult(json.read(e.getKpisJson(), Kpis.class),
                json.read(e.getTimelineJson(), TIMELINE), e.getProcessedEvents());
        return new SimulationRun(e.getId(), e.getScenarioId(), e.getScenarioName(),
                json.read(e.getParametersJson(), ScenarioParameters.class), result, e.getExecutedAt(), e.getComputeMillis());
    }
}
