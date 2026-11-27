package com.mckevin.warehousetwin.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Un scénario nommé : une configuration d'entrepôt que l'on peut exécuter et rejouer. */
public record Scenario(UUID id, String name, String description, ScenarioParameters parameters, Instant createdAt) {

    public static final int MAX_NAME_LENGTH = 80;
    public static final int MAX_DESCRIPTION_LENGTH = 500;

    public Scenario {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(parameters, "parameters");
        Objects.requireNonNull(createdAt, "createdAt");
        name = name == null ? "" : name.strip();
        description = description == null ? "" : description.strip();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            throw new InvalidScenarioException(List.of("Le nom doit contenir entre 1 et " + MAX_NAME_LENGTH + " caractères."));
        }
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidScenarioException(List.of("La description ne doit pas dépasser " + MAX_DESCRIPTION_LENGTH + " caractères."));
        }
    }
}
