package com.mckevin.warehousetwin.adapter.in.web;

import com.mckevin.warehousetwin.domain.model.ScenarioParameters;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Corps des requêtes de création et de modification d'un scénario. */
record ScenarioRequest(String name, String description, @NotNull @Valid Parameters parameters) {

    /** Paramètres reçus : tous obligatoires ; leur cohérence est vérifiée par le domaine. */
    record Parameters(
            @NotNull Integer durationHours,
            @NotNull Integer docks,
            @NotNull Integer storageCapacity,
            @NotNull Integer initialStock,
            @NotNull Integer pickers,
            @NotNull Double truckInterarrivalMinutes,
            @NotNull Integer palletsPerTruckMin,
            @NotNull Integer palletsPerTruckMax,
            @NotNull Double unloadMinutesPerPallet,
            @NotNull Double orderInterarrivalMinutes,
            @NotNull Integer palletsPerOrderMin,
            @NotNull Integer palletsPerOrderMax,
            @NotNull Double pickMinutesPerPallet,
            @NotNull Long seed) {

        ScenarioParameters toDomain() {
            return new ScenarioParameters(durationHours, docks, storageCapacity, initialStock, pickers,
                    truckInterarrivalMinutes, palletsPerTruckMin, palletsPerTruckMax, unloadMinutesPerPallet,
                    orderInterarrivalMinutes, palletsPerOrderMin, palletsPerOrderMax, pickMinutesPerPallet, seed);
        }
    }
}
