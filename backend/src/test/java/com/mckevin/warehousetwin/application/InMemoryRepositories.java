package com.mckevin.warehousetwin.application;

import com.mckevin.warehousetwin.application.port.out.RunRepository;
import com.mckevin.warehousetwin.application.port.out.ScenarioRepository;
import com.mckevin.warehousetwin.domain.model.Scenario;
import com.mckevin.warehousetwin.domain.model.SimulationRun;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Adaptateurs en mémoire pour tester les cas d'usage sans base de données. */
final class InMemoryRepositories {

    final Map<UUID, Scenario> scenarios = new LinkedHashMap<>();
    final Map<UUID, SimulationRun> runs = new LinkedHashMap<>();

    final ScenarioRepository scenarioRepository = new ScenarioRepository() {
        @Override public Scenario save(Scenario s) { scenarios.put(s.id(), s); return s; }
        @Override public Optional<Scenario> findById(UUID id) { return Optional.ofNullable(scenarios.get(id)); }
        @Override public List<Scenario> findAll() {
            return scenarios.values().stream().sorted(Comparator.comparing(Scenario::createdAt).reversed()).toList();
        }
        @Override public boolean existsByName(String name, UUID excludedId) {
            return scenarios.values().stream().anyMatch(s -> s.name().equalsIgnoreCase(name) && !s.id().equals(excludedId));
        }
        @Override public void deleteById(UUID id) {
            scenarios.remove(id);
            runs.values().removeIf(r -> r.scenarioId().equals(id));
        }
    };

    final RunRepository runRepository = new RunRepository() {
        @Override public SimulationRun save(SimulationRun r) { runs.put(r.id(), r); return r; }
        @Override public Optional<SimulationRun> findById(UUID id) { return Optional.ofNullable(runs.get(id)); }
        @Override public List<SimulationRun> findByScenarioId(UUID scenarioId) {
            return runs.values().stream().filter(r -> r.scenarioId().equals(scenarioId))
                    .sorted(Comparator.comparing(SimulationRun::executedAt).reversed()).toList();
        }
    };
}
