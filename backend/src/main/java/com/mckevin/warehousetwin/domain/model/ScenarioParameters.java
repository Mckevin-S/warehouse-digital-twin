package com.mckevin.warehousetwin.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Paramètres d'un scénario d'entrepôt. Les durées sont en minutes, la durée simulée en heures.
 *
 * @param durationHours             durée simulée (1 à 720 h)
 * @param docks                     nombre de quais de déchargement
 * @param storageCapacity           capacité de stockage, en palettes
 * @param initialStock              stock au démarrage, en palettes
 * @param pickers                   nombre de préparateurs de commandes
 * @param truckInterarrivalMinutes  temps moyen entre deux arrivées de camions (loi exponentielle)
 * @param palletsPerTruckMin        palettes par camion, minimum
 * @param palletsPerTruckMax        palettes par camion, maximum
 * @param unloadMinutesPerPallet    temps de déchargement d'une palette
 * @param orderInterarrivalMinutes  temps moyen entre deux commandes (loi exponentielle)
 * @param palletsPerOrderMin        palettes par commande, minimum
 * @param palletsPerOrderMax        palettes par commande, maximum
 * @param pickMinutesPerPallet      temps de préparation d'une palette
 * @param seed                      graine du générateur aléatoire
 */
public record ScenarioParameters(
        int durationHours,
        int docks,
        int storageCapacity,
        int initialStock,
        int pickers,
        double truckInterarrivalMinutes,
        int palletsPerTruckMin,
        int palletsPerTruckMax,
        double unloadMinutesPerPallet,
        double orderInterarrivalMinutes,
        int palletsPerOrderMin,
        int palletsPerOrderMax,
        double pickMinutesPerPallet,
        long seed) {

    public static final int MAX_DURATION_HOURS = 720;

    public ScenarioParameters {
        List<String> errors = new ArrayList<>();
        if (durationHours < 1 || durationHours > MAX_DURATION_HOURS) {
            errors.add("La durée doit être comprise entre 1 et " + MAX_DURATION_HOURS + " heures.");
        }
        if (docks < 1) errors.add("Il faut au moins un quai.");
        if (pickers < 1) errors.add("Il faut au moins un préparateur.");
        if (storageCapacity < 1) errors.add("La capacité de stockage doit être d'au moins une palette.");
        if (initialStock < 0 || initialStock > storageCapacity) {
            errors.add("Le stock initial doit être compris entre 0 et la capacité de stockage.");
        }
        if (!(truckInterarrivalMinutes > 0)) errors.add("Le temps entre deux camions doit être positif.");
        if (!(orderInterarrivalMinutes > 0)) errors.add("Le temps entre deux commandes doit être positif.");
        if (!(unloadMinutesPerPallet > 0)) errors.add("Le temps de déchargement par palette doit être positif.");
        if (!(pickMinutesPerPallet > 0)) errors.add("Le temps de préparation par palette doit être positif.");
        if (palletsPerTruckMin < 1 || palletsPerTruckMax < palletsPerTruckMin) {
            errors.add("Les palettes par camion doivent vérifier 1 ≤ minimum ≤ maximum.");
        }
        if (palletsPerOrderMin < 1 || palletsPerOrderMax < palletsPerOrderMin) {
            errors.add("Les palettes par commande doivent vérifier 1 ≤ minimum ≤ maximum.");
        }
        if (palletsPerOrderMax > storageCapacity) {
            errors.add("Une commande ne peut pas demander plus de palettes que la capacité de stockage.");
        }
        if (!errors.isEmpty()) {
            throw new InvalidScenarioException(errors);
        }
    }

    long durationSeconds() {
        return durationHours * 3600L;
    }
}
