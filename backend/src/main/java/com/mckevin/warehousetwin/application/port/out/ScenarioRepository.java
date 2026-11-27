package com.mckevin.warehousetwin.application.port.out;

import com.mckevin.warehousetwin.domain.model.Scenario;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScenarioRepository {

    Scenario save(Scenario scenario);

    Optional<Scenario> findById(UUID id);

    /** Les scénarios, du plus récent au plus ancien. */
    List<Scenario> findAll();

    boolean existsByName(String name, UUID excludedId);

    void deleteById(UUID id);
}
