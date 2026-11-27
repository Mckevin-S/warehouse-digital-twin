package com.mckevin.warehousetwin.application;

import com.mckevin.warehousetwin.domain.model.InvalidScenarioException;
import com.mckevin.warehousetwin.domain.model.NotFoundException;
import com.mckevin.warehousetwin.domain.model.Scenario;
import com.mckevin.warehousetwin.domain.model.ScenarioBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScenarioServiceTest {

    private final InMemoryRepositories repositories = new InMemoryRepositories();
    private final ScenarioService service = new ScenarioService(repositories.scenarioRepository, new TestClock(), UUID::randomUUID);

    @Test
    @DisplayName("crée un scénario en nettoyant le nom et la description")
    void createsScenario() {
        Scenario created = service.create("  Journée type  ", " Une journée ordinaire ", ScenarioBuilder.reference().build());

        assertThat(created.name()).isEqualTo("Journée type");
        assertThat(created.description()).isEqualTo("Une journée ordinaire");
        assertThat(service.scenario(created.id())).isEqualTo(created);
    }

    @Test
    @DisplayName("liste les scénarios du plus récent au plus ancien")
    void listsMostRecentFirst() {
        Scenario first = service.create("Premier", "", ScenarioBuilder.reference().build());
        Scenario second = service.create("Second", "", ScenarioBuilder.reference().build());

        assertThat(service.scenarios()).containsExactly(second, first);
    }

    @Test
    @DisplayName("refuse un nom vide, trop long ou déjà utilisé (à la casse près)")
    void rejectsInvalidOrDuplicateNames() {
        service.create("Pic de Noël", null, ScenarioBuilder.reference().build());

        assertThatThrownBy(() -> service.create("   ", "", ScenarioBuilder.reference().build()))
                .isInstanceOf(InvalidScenarioException.class);
        assertThatThrownBy(() -> service.create("x".repeat(81), "", ScenarioBuilder.reference().build()))
                .isInstanceOf(InvalidScenarioException.class);
        assertThatThrownBy(() -> service.create("pic de noël", "", ScenarioBuilder.reference().build()))
                .isInstanceOf(DuplicateScenarioNameException.class)
                .hasMessage("Un scénario nommé « pic de noël » existe déjà.");
        assertThatThrownBy(() -> service.create("Long", "d".repeat(501), ScenarioBuilder.reference().build()))
                .isInstanceOf(InvalidScenarioException.class);
    }

    @Test
    @DisplayName("modifie un scénario en gardant sa date de création ; il peut garder son propre nom")
    void updatesScenario() {
        Scenario created = service.create("Référence", "", ScenarioBuilder.reference().build());

        Scenario updated = service.update(created.id(), "Référence", "Avec 4 quais", ScenarioBuilder.reference().docks(4).build());

        assertThat(updated.createdAt()).isEqualTo(created.createdAt());
        assertThat(updated.parameters().docks()).isEqualTo(4);
        assertThat(service.scenario(created.id()).description()).isEqualTo("Avec 4 quais");
    }

    @Test
    @DisplayName("ne peut pas prendre le nom d'un autre scénario en modification")
    void updateRejectsOtherScenarioName() {
        service.create("A", "", ScenarioBuilder.reference().build());
        Scenario b = service.create("B", "", ScenarioBuilder.reference().build());

        assertThatThrownBy(() -> service.update(b.id(), "a", "", ScenarioBuilder.reference().build()))
                .isInstanceOf(DuplicateScenarioNameException.class);
    }

    @Test
    @DisplayName("supprime un scénario ; un identifiant inconnu donne une erreur claire")
    void deletesScenario() {
        Scenario created = service.create("À supprimer", "", ScenarioBuilder.reference().build());

        service.delete(created.id());

        assertThat(service.scenarios()).isEmpty();
        UUID unknown = UUID.randomUUID();
        assertThatThrownBy(() -> service.scenario(unknown)).isInstanceOf(NotFoundException.class)
                .hasMessage("Scénario introuvable : " + unknown);
        assertThatThrownBy(() -> service.delete(unknown)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.update(unknown, "x", "", ScenarioBuilder.reference().build()))
                .isInstanceOf(NotFoundException.class);
    }
}
