package com.mckevin.warehousetwin.application;

import com.mckevin.warehousetwin.domain.model.KpiComparison;
import com.mckevin.warehousetwin.domain.model.NotFoundException;
import com.mckevin.warehousetwin.domain.model.Scenario;
import com.mckevin.warehousetwin.domain.model.ScenarioBuilder;
import com.mckevin.warehousetwin.domain.model.SimulationRun;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimulationServiceTest {

    private final InMemoryRepositories repositories = new InMemoryRepositories();
    private final TestClock clock = new TestClock();
    private final ScenarioService scenarios = new ScenarioService(repositories.scenarioRepository, clock, UUID::randomUUID);
    private final SimulationService simulations =
            new SimulationService(repositories.scenarioRepository, repositories.runRepository, clock, UUID::randomUUID);

    @Test
    @DisplayName("exécute un scénario et enregistre le résultat avec une copie des paramètres")
    void runsScenario() {
        Scenario scenario = scenarios.create("Référence", "", ScenarioBuilder.reference().build());

        SimulationRun run = simulations.run(scenario.id());

        assertThat(run.scenarioName()).isEqualTo("Référence");
        assertThat(run.parameters()).isEqualTo(scenario.parameters());
        assertThat(run.result().kpis().trucksArrived()).isPositive();
        assertThat(simulations.runById(run.id())).isEqualTo(run);
    }

    @Test
    @DisplayName("rejouer un scénario redonne les mêmes indicateurs")
    void replayGivesSameKpis() {
        Scenario scenario = scenarios.create("Référence", "", ScenarioBuilder.reference().build());

        SimulationRun first = simulations.run(scenario.id());
        SimulationRun second = simulations.run(scenario.id());

        assertThat(second.id()).isNotEqualTo(first.id());
        assertThat(second.result()).isEqualTo(first.result());
        assertThat(simulations.runsOf(scenario.id())).containsExactly(second, first);
    }

    @Test
    @DisplayName("modifier le scénario ne change pas une exécution passée")
    void pastRunsKeepTheirParameters() {
        Scenario scenario = scenarios.create("Référence", "", ScenarioBuilder.reference().build());
        SimulationRun before = simulations.run(scenario.id());

        scenarios.update(scenario.id(), "Référence", "", ScenarioBuilder.reference().docks(5).build());

        assertThat(simulations.runById(before.id()).parameters().docks()).isEqualTo(3);
        assertThat(simulations.run(scenario.id()).parameters().docks()).isEqualTo(5);
    }

    @Test
    @DisplayName("compare deux exécutions : des renforts réduisent l'attente des camions lors d'un pic")
    void comparesRuns() {
        Scenario pic = scenarios.create("Pic", "", ScenarioBuilder.reference().truckInterarrivalMinutes(20).orderInterarrivalMinutes(6).build());
        Scenario renforts = scenarios.create("Pic avec renforts", "",
                ScenarioBuilder.reference().truckInterarrivalMinutes(20).orderInterarrivalMinutes(6).docks(4).pickers(7).build());

        List<KpiComparison.Difference> differences =
                simulations.compare(simulations.run(pic.id()).id(), simulations.run(renforts.id()).id());

        assertThat(differences).filteredOn(d -> d.key().equals("averageTruckWaitMinutes")).singleElement()
                .satisfies(d -> assertThat(d.verdict()).isNotEqualTo(KpiComparison.Verdict.WORSENED));
        assertThat(differences).filteredOn(d -> d.key().equals("averageOrderLeadTimeMinutes")).singleElement()
                .satisfies(d -> assertThat(d.verdict()).isEqualTo(KpiComparison.Verdict.IMPROVED));
    }

    @Test
    @DisplayName("un scénario ou une exécution inconnus donnent une erreur claire")
    void unknownIds() {
        UUID unknown = UUID.randomUUID();
        assertThatThrownBy(() -> simulations.run(unknown)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> simulations.runsOf(unknown)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> simulations.runById(unknown)).isInstanceOf(NotFoundException.class)
                .hasMessage("Exécution introuvable : " + unknown);
    }

    @Test
    @DisplayName("supprimer un scénario supprime ses exécutions")
    void deletingScenarioDeletesRuns() {
        Scenario scenario = scenarios.create("Éphémère", "", ScenarioBuilder.reference().build());
        SimulationRun run = simulations.run(scenario.id());

        scenarios.delete(scenario.id());

        assertThatThrownBy(() -> simulations.runById(run.id())).isInstanceOf(NotFoundException.class);
    }
}
