package com.mckevin.warehousetwin.adapter.out.persistence;

import com.mckevin.warehousetwin.application.port.out.ScenarioRepository;
import com.mckevin.warehousetwin.domain.model.Scenario;
import com.mckevin.warehousetwin.domain.model.ScenarioParameters;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class JpaScenarioRepository implements ScenarioRepository {

    private final SpringDataScenarioRepository scenarios;
    private final SpringDataRunRepository runs;
    private final JsonCodec json;

    JpaScenarioRepository(SpringDataScenarioRepository scenarios, SpringDataRunRepository runs, JsonCodec json) {
        this.scenarios = scenarios;
        this.runs = runs;
        this.json = json;
    }

    @Override
    public Scenario save(Scenario s) {
        scenarios.save(new ScenarioEntity(s.id(), s.name(), s.description(), json.write(s.parameters()), s.createdAt()));
        return s;
    }

    @Override
    public Optional<Scenario> findById(UUID id) {
        return scenarios.findById(id).map(this::toDomain);
    }

    @Override
    public List<Scenario> findAll() {
        return scenarios.findAllByOrderByCreatedAtDesc().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByName(String name, UUID excludedId) {
        return scenarios.existsByNameIgnoreCaseAndIdNot(name, excludedId);
    }

    @Override
    public void deleteById(UUID id) {
        runs.deleteByScenarioId(id);
        scenarios.deleteById(id);
    }

    private Scenario toDomain(ScenarioEntity e) {
        return new Scenario(e.getId(), e.getName(), e.getDescription(),
                json.read(e.getParametersJson(), ScenarioParameters.class), e.getCreatedAt());
    }
}
