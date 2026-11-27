package com.mckevin.warehousetwin.domain.model;

/** Construit des scénarios de test à partir d'un entrepôt de référence. */
public final class ScenarioBuilder {

    int durationHours = 24;
    int docks = 3;
    int storageCapacity = 600;
    int initialStock = 200;
    int pickers = 4;
    double truckInterarrivalMinutes = 40;
    int palletsPerTruckMin = 10;
    int palletsPerTruckMax = 26;
    double unloadMinutesPerPallet = 2.5;
    double orderInterarrivalMinutes = 12;
    int palletsPerOrderMin = 1;
    int palletsPerOrderMax = 6;
    double pickMinutesPerPallet = 6;
    long seed = 2027;

    public static ScenarioBuilder reference() {
        return new ScenarioBuilder();
    }

    public ScenarioBuilder durationHours(int v) { durationHours = v; return this; }
    public ScenarioBuilder docks(int v) { docks = v; return this; }
    public ScenarioBuilder storageCapacity(int v) { storageCapacity = v; return this; }
    public ScenarioBuilder initialStock(int v) { initialStock = v; return this; }
    public ScenarioBuilder pickers(int v) { pickers = v; return this; }
    public ScenarioBuilder truckInterarrivalMinutes(double v) { truckInterarrivalMinutes = v; return this; }
    public ScenarioBuilder palletsPerTruck(int min, int max) { palletsPerTruckMin = min; palletsPerTruckMax = max; return this; }
    public ScenarioBuilder unloadMinutesPerPallet(double v) { unloadMinutesPerPallet = v; return this; }
    public ScenarioBuilder orderInterarrivalMinutes(double v) { orderInterarrivalMinutes = v; return this; }
    public ScenarioBuilder palletsPerOrder(int min, int max) { palletsPerOrderMin = min; palletsPerOrderMax = max; return this; }
    public ScenarioBuilder pickMinutesPerPallet(double v) { pickMinutesPerPallet = v; return this; }
    public ScenarioBuilder seed(long v) { seed = v; return this; }

    public ScenarioParameters build() {
        return new ScenarioParameters(durationHours, docks, storageCapacity, initialStock, pickers,
                truckInterarrivalMinutes, palletsPerTruckMin, palletsPerTruckMax, unloadMinutesPerPallet,
                orderInterarrivalMinutes, palletsPerOrderMin, palletsPerOrderMax, pickMinutesPerPallet, seed);
    }
}
