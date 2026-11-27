package com.mckevin.warehousetwin.domain.model;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import static org.assertj.core.api.Assertions.assertThat;

/** Invariants physiques du jumeau numérique, vérifiés sur des scénarios tirés au hasard. */
class WarehouseSimulationPropertiesTest {

    @Provide
    Arbitrary<ScenarioParameters> scenarios() {
        Arbitrary<Integer> capacity = Arbitraries.integers().between(30, 1_000);
        return Combinators.combine(
                        capacity,
                        Arbitraries.integers().between(1, 5),          // quais
                        Arbitraries.integers().between(1, 8),          // préparateurs
                        Arbitraries.doubles().between(5, 120),         // minutes entre camions
                        Arbitraries.doubles().between(2, 60),          // minutes entre commandes
                        Arbitraries.integers().between(1, 48),         // durée en heures
                        Arbitraries.longs())                           // graine
                .flatAs((cap, docks, pickers, truckGap, orderGap, hours, seed) ->
                        Arbitraries.integers().between(0, cap).map(initial -> ScenarioBuilder.reference()
                                .storageCapacity(cap).initialStock(initial).docks(docks).pickers(pickers)
                                .truckInterarrivalMinutes(truckGap).orderInterarrivalMinutes(orderGap)
                                .palletsPerOrder(1, Math.min(6, cap)).durationHours(hours).seed(seed).build()));
    }

    @Property(tries = 150)
    void replayIsDeterministic(@ForAll("scenarios") ScenarioParameters scenario) {
        assertThat(WarehouseSimulation.run(scenario)).isEqualTo(WarehouseSimulation.run(scenario));
    }

    @Property(tries = 300)
    void palletsAreConserved(@ForAll("scenarios") ScenarioParameters scenario) {
        Kpis k = WarehouseSimulation.run(scenario).kpis();
        int inPreparation = scenario.initialStock() + k.palletsReceived() - k.palletsShipped() - k.finalStock();

        // Les palettes en cours de préparation ont quitté le stock sans être encore expédiées.
        assertThat(inPreparation).isBetween(0, scenario.pickers() * scenario.palletsPerOrderMax());
    }

    @Property(tries = 300)
    void stockStaysWithinCapacity(@ForAll("scenarios") ScenarioParameters scenario) {
        SimulationResult result = WarehouseSimulation.run(scenario);
        assertThat(result.kpis().maxStock()).isBetween(0, scenario.storageCapacity());
        assertThat(result.timeline()).allSatisfy(point -> {
            assertThat(point.stock()).isBetween(0, scenario.storageCapacity());
            assertThat(point.busyDocks()).isBetween(0, scenario.docks());
            assertThat(point.busyPickers()).isBetween(0, scenario.pickers());
        });
    }

    @Property(tries = 300)
    void trucksAndOrdersAreAccountedFor(@ForAll("scenarios") ScenarioParameters scenario) {
        Kpis k = WarehouseSimulation.run(scenario).kpis();
        int beingUnloaded = k.trucksArrived() - k.trucksUnloaded() - k.trucksWaitingAtEnd();
        int beingPicked = k.ordersReceived() - k.ordersShipped() - k.ordersBacklogAtEnd();

        assertThat(beingUnloaded).isBetween(0, scenario.docks());
        assertThat(beingPicked).isBetween(0, scenario.pickers());
    }

    @Property(tries = 300)
    void ratesAreBetweenZeroAndOne(@ForAll("scenarios") ScenarioParameters scenario) {
        Kpis k = WarehouseSimulation.run(scenario).kpis();
        assertThat(k.dockUtilization()).isBetween(0.0, 1.0);
        assertThat(k.pickerUtilization()).isBetween(0.0, 1.0);
        assertThat(k.serviceLevel()).isBetween(0.0, 1.0);
        assertThat(k.averageStock()).isBetween(0.0, (double) scenario.storageCapacity());
    }
}
