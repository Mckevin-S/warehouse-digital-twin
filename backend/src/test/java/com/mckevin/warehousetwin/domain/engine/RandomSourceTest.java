package com.mckevin.warehousetwin.domain.engine;

import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RandomSourceTest {

    @Property(tries = 50)
    @Label("la même graine produit la même suite de tirages")
    void sameSeedSameSequence(@ForAll long seed) {
        RandomSource a = new RandomSource(seed);
        RandomSource b = new RandomSource(seed);
        for (int i = 0; i < 100; i++) {
            assertThat(a.exponentialSeconds(300)).isEqualTo(b.exponentialSeconds(300));
            assertThat(a.uniformInt(1, 20)).isEqualTo(b.uniformInt(1, 20));
        }
    }

    @Property(tries = 200)
    @Label("les entiers uniformes restent dans les bornes, incluses")
    void uniformIntStaysInBounds(@ForAll long seed, @ForAll @IntRange(min = 1, max = 50) int min,
                                 @ForAll @IntRange(min = 0, max = 50) int width) {
        RandomSource random = new RandomSource(seed);
        int value = random.uniformInt(min, min + width);
        assertThat(value).isBetween(min, min + width);
    }

    @Property(tries = 100)
    @Label("les durées exponentielles valent au moins une seconde")
    void exponentialIsAtLeastOneSecond(@ForAll long seed, @ForAll @DoubleRange(min = 0.01, max = 10_000) double mean) {
        assertThat(new RandomSource(seed).exponentialSeconds(mean)).isGreaterThanOrEqualTo(1);
    }

    @Test
    @DisplayName("la moyenne empirique des durées exponentielles approche la moyenne demandée")
    void exponentialMeanIsCloseToTarget() {
        RandomSource random = new RandomSource(42);
        double mean = LongStream.range(0, 50_000).map(i -> random.exponentialSeconds(600)).average().orElseThrow();
        assertThat(mean).isBetween(585.0, 615.0);
    }

    @Test
    @DisplayName("refuse une moyenne nulle et des bornes inversées")
    void rejectsInvalidArguments() {
        RandomSource random = new RandomSource(1);
        assertThatThrownBy(() -> random.exponentialSeconds(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> random.uniformInt(5, 4)).isInstanceOf(IllegalArgumentException.class);
        assertThat(random.uniformInt(7, 7)).isEqualTo(7);
    }
}
