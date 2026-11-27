package com.mckevin.warehousetwin.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

class ScenarioParametersTest {

    @Test
    @DisplayName("le scénario de référence est valide")
    void referenceIsValid() {
        assertThatCode(() -> ScenarioBuilder.reference().build()).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("liste toutes les erreurs d'un scénario incohérent en une seule fois")
    void reportsEveryError() {
        InvalidScenarioException e = catchThrowableOfType(() -> ScenarioBuilder.reference()
                .durationHours(0).docks(0).pickers(0).initialStock(-1).truckInterarrivalMinutes(0)
                .palletsPerTruck(5, 3).build(), InvalidScenarioException.class);

        assertThat(e.errors()).containsExactlyInAnyOrder(
                "La durée doit être comprise entre 1 et 720 heures.",
                "Il faut au moins un quai.",
                "Il faut au moins un préparateur.",
                "Le stock initial doit être compris entre 0 et la capacité de stockage.",
                "Le temps entre deux camions doit être positif.",
                "Les palettes par camion doivent vérifier 1 ≤ minimum ≤ maximum.");
    }

    @Test
    @DisplayName("accepte les valeurs limites")
    void acceptsBoundaries() {
        assertThatCode(() -> ScenarioBuilder.reference().durationHours(1).build()).doesNotThrowAnyException();
        assertThatCode(() -> ScenarioBuilder.reference().durationHours(720).build()).doesNotThrowAnyException();
        assertThatCode(() -> ScenarioBuilder.reference().initialStock(0).build()).doesNotThrowAnyException();
        assertThatCode(() -> ScenarioBuilder.reference().storageCapacity(200).initialStock(200).build())
                .doesNotThrowAnyException();
        assertThatCode(() -> ScenarioBuilder.reference().palletsPerTruck(1, 1).palletsPerOrder(1, 1).build())
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("refuse les valeurs juste au-delà des limites")
    void rejectsJustOutside() {
        assertThat(errorsOf(ScenarioBuilder.reference().durationHours(721)))
                .containsExactly("La durée doit être comprise entre 1 et 720 heures.");
        assertThat(errorsOf(ScenarioBuilder.reference().storageCapacity(100).initialStock(101).palletsPerOrder(1, 6)))
                .containsExactly("Le stock initial doit être compris entre 0 et la capacité de stockage.");
        assertThat(errorsOf(ScenarioBuilder.reference().storageCapacity(5).initialStock(0).palletsPerOrder(1, 6)))
                .containsExactly("Une commande ne peut pas demander plus de palettes que la capacité de stockage.");
        assertThat(errorsOf(ScenarioBuilder.reference().palletsPerOrder(0, 3)))
                .containsExactly("Les palettes par commande doivent vérifier 1 ≤ minimum ≤ maximum.");
        assertThat(errorsOf(ScenarioBuilder.reference().storageCapacity(0).initialStock(0).palletsPerOrder(1, 1)))
                .contains("La capacité de stockage doit être d'au moins une palette.");
        assertThat(errorsOf(ScenarioBuilder.reference().orderInterarrivalMinutes(0)))
                .containsExactly("Le temps entre deux commandes doit être positif.");
        assertThat(errorsOf(ScenarioBuilder.reference().unloadMinutesPerPallet(0)))
                .containsExactly("Le temps de déchargement par palette doit être positif.");
        assertThat(errorsOf(ScenarioBuilder.reference().pickMinutesPerPallet(-1)))
                .containsExactly("Le temps de préparation par palette doit être positif.");
        assertThat(errorsOf(ScenarioBuilder.reference().truckInterarrivalMinutes(Double.NaN)))
                .containsExactly("Le temps entre deux camions doit être positif.");
    }

    private static java.util.List<String> errorsOf(ScenarioBuilder builder) {
        return catchThrowableOfType(builder::build, InvalidScenarioException.class).errors();
    }
}
