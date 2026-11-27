package com.mckevin.warehousetwin.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class WarehouseSimulationTest {

    @Test
    @DisplayName("un scénario rejoué avec la même graine donne exactement le même résultat")
    void replayIsIdentical() {
        ScenarioParameters scenario = ScenarioBuilder.reference().build();
        assertThat(WarehouseSimulation.run(scenario)).isEqualTo(WarehouseSimulation.run(scenario));
    }

    @Test
    @DisplayName("une autre graine donne une autre exécution")
    void otherSeedOtherRun() {
        SimulationResult a = WarehouseSimulation.run(ScenarioBuilder.reference().seed(1).build());
        SimulationResult b = WarehouseSimulation.run(ScenarioBuilder.reference().seed(2).build());
        assertThat(a.kpis()).isNotEqualTo(b.kpis());
    }

    @Test
    @DisplayName("le scénario de référence fait tourner l'entrepôt : camions déchargés, commandes expédiées")
    void referenceScenarioFlows() {
        Kpis k = WarehouseSimulation.run(ScenarioBuilder.reference().build()).kpis();

        assertThat(k.trucksArrived()).isBetween(25, 50);       // 24 h / 40 min ≈ 36 camions
        assertThat(k.ordersReceived()).isBetween(90, 150);     // 24 h / 12 min ≈ 120 commandes
        assertThat(k.trucksUnloaded()).isPositive();
        assertThat(k.ordersShipped()).isPositive();
        assertThat(k.dockUtilization()).isBetween(0.05, 1.0);
        assertThat(k.pickerUtilization()).isBetween(0.05, 1.0);
    }

    @Test
    @DisplayName("la courbe d'état est relevée toutes les 15 minutes, du début à la fin incluse")
    void timelineIsSampledEvery15Minutes() {
        SimulationResult result = WarehouseSimulation.run(ScenarioBuilder.reference().durationHours(2).build());

        assertThat(result.timeline()).extracting(TimelinePoint::minute)
                .containsExactly(0, 15, 30, 45, 60, 75, 90, 105, 120);
        assertThat(result.timeline().get(0).stock()).isEqualTo(200);
    }

    @Test
    @DisplayName("un entrepôt trop petit refuse des palettes et plafonne son stock à la capacité")
    void smallWarehouseRefusesPallets() {
        Kpis k = WarehouseSimulation.run(ScenarioBuilder.reference()
                .storageCapacity(80).initialStock(60).truckInterarrivalMinutes(15).orderInterarrivalMinutes(60)
                .build()).kpis();

        assertThat(k.palletsRefused()).isPositive();
        assertThat(k.maxStock()).isEqualTo(80);
    }

    @Test
    @DisplayName("sans réception et sans stock, aucune commande ne part et le taux de service s'effondre")
    void noStockNoShipping() {
        Kpis k = WarehouseSimulation.run(ScenarioBuilder.reference()
                .initialStock(0).truckInterarrivalMinutes(100_000).durationHours(24).build()).kpis();

        assertThat(k.ordersShipped()).isZero();
        assertThat(k.ordersBacklogAtEnd()).isEqualTo(k.ordersReceived());
        assertThat(k.serviceLevel()).isZero();
        assertThat(k.pickerUtilization()).isZero();
        assertThat(k.averageOrderLeadTimeMinutes()).isZero();
    }

    @Test
    @DisplayName("un entrepôt calme sert toutes ses commandes à temps")
    void quietWarehouseServesOnTime() {
        Kpis k = WarehouseSimulation.run(ScenarioBuilder.reference()
                .initialStock(500).orderInterarrivalMinutes(90).pickers(6).build()).kpis();

        assertThat(k.serviceLevel()).isEqualTo(1.0);
        assertThat(k.averageOrderLeadTimeMinutes()).isLessThan(WarehouseSimulation.SERVICE_TARGET_MINUTES);
    }

    @ParameterizedTest(name = "graine {0}")
    @ValueSource(longs = {1, 7, 42, 2027, 99_999})
    @DisplayName("ajouter un quai ne fait jamais attendre les camions plus longtemps")
    void moreDocksNeverIncreaseTruckWaits(long seed) {
        ScenarioBuilder busy = ScenarioBuilder.reference().seed(seed).truckInterarrivalMinutes(18).docks(2);
        Kpis twoDocks = WarehouseSimulation.run(busy.build()).kpis();
        Kpis threeDocks = WarehouseSimulation.run(busy.docks(3).build()).kpis();

        assertThat(threeDocks.averageTruckWaitMinutes()).isLessThanOrEqualTo(twoDocks.averageTruckWaitMinutes());
        assertThat(threeDocks.maxTruckWaitMinutes()).isLessThanOrEqualTo(twoDocks.maxTruckWaitMinutes());
    }

    @Test
    @DisplayName("un quai saturé fait attendre les camions ; le p95 encadre la moyenne et le maximum")
    void saturatedDockMakesTrucksWait() {
        Kpis k = WarehouseSimulation.run(ScenarioBuilder.reference()
                .docks(1).truckInterarrivalMinutes(30).palletsPerTruck(14, 20).build()).kpis();

        assertThat(k.averageTruckWaitMinutes()).isPositive();
        assertThat(k.p95TruckWaitMinutes()).isBetween(k.averageTruckWaitMinutes(), k.maxTruckWaitMinutes());
        assertThat(k.dockUtilization()).isGreaterThan(0.8);
    }
}
