package com.mckevin.warehousetwin.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StatisticsTest {

    @Test
    @DisplayName("moyenne, maximum et percentile convertis en minutes")
    void computesInMinutes() {
        List<Long> seconds = List.of(60L, 120L, 180L, 240L, 600L);
        assertThat(Statistics.meanMinutes(seconds)).isEqualTo(4.0);
        assertThat(Statistics.maxMinutes(seconds)).isEqualTo(10.0);
        assertThat(Statistics.percentileMinutes(seconds, 50)).isEqualTo(3.0);
        assertThat(Statistics.percentileMinutes(seconds, 95)).isEqualTo(10.0);
        assertThat(Statistics.percentileMinutes(seconds, 80)).isEqualTo(4.0);
    }

    @Test
    @DisplayName("une liste vide donne zéro, sans erreur")
    void emptyListGivesZero() {
        assertThat(Statistics.meanMinutes(List.of())).isZero();
        assertThat(Statistics.maxMinutes(List.of())).isZero();
        assertThat(Statistics.percentileMinutes(List.of(), 95)).isZero();
    }

    @Test
    @DisplayName("les ratios sont arrondis à quatre décimales et nuls si rien n'est disponible")
    void ratios() {
        assertThat(Statistics.ratio(1, 3)).isEqualTo(0.3333);
        assertThat(Statistics.ratio(5, 0)).isZero();
        assertThat(Statistics.round2(1.005)).isEqualTo(1.0);
        assertThat(Statistics.round2(2.346)).isEqualTo(2.35);
    }
}
