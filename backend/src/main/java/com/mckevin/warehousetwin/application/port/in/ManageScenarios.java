package com.mckevin.warehousetwin.application.port.in;

import com.mckevin.warehousetwin.domain.model.Scenario;
import com.mckevin.warehousetwin.domain.model.ScenarioParameters;

import java.util.List;
import java.util.UUID;

/** Créer, consulter, modifier et supprimer des scénarios. */
public interface ManageScenarios {

    Scenario create(String name, String description, ScenarioParameters parameters);

    Scenario update(UUID id, String name, String description, ScenarioParameters parameters);

    List<Scenario> scenarios();

    Scenario scenario(UUID id);

    void delete(UUID id);
}
