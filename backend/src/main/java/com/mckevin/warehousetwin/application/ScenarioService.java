package com.mckevin.warehousetwin.application;

import com.mckevin.warehousetwin.application.port.in.ManageScenarios;
import com.mckevin.warehousetwin.application.port.out.ScenarioRepository;
import com.mckevin.warehousetwin.domain.model.NotFoundException;
import com.mckevin.warehousetwin.domain.model.Scenario;
import com.mckevin.warehousetwin.domain.model.ScenarioParameters;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class ScenarioService implements ManageScenarios {

    private final ScenarioRepository scenarios;
    private final Clock clock;
    private final Supplier<UUID> ids;

    public ScenarioService(ScenarioRepository scenarios, Clock clock, Supplier<UUID> ids) {
        this.scenarios = scenarios;
        this.clock = clock;
        this.ids = ids;
    }

    @Override
    public Scenario create(String name, String description, ScenarioParameters parameters) {
        Scenario scenario = new Scenario(ids.get(), name, description, parameters, clock.instant());
        ensureUniqueName(scenario.name(), scenario.id());
        return scenarios.save(scenario);
    }

    @Override
    public Scenario update(UUID id, String name, String description, ScenarioParameters parameters) {
        Scenario existing = scenario(id);
        Scenario updated = new Scenario(id, name, description, parameters, existing.createdAt());
        ensureUniqueName(updated.name(), id);
        return scenarios.save(updated);
    }

    @Override
    public List<Scenario> scenarios() {
        return scenarios.findAll();
    }

    @Override
    public Scenario scenario(UUID id) {
        return scenarios.findById(id).orElseThrow(() -> new NotFoundException("Scénario", id));
    }

    @Override
    public void delete(UUID id) {
        scenario(id);
        scenarios.deleteById(id);
    }

    private void ensureUniqueName(String name, UUID id) {
        if (scenarios.existsByName(name, id)) {
            throw new DuplicateScenarioNameException(name);
        }
    }
}
