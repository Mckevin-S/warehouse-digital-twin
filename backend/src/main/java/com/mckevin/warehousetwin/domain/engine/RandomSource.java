package com.mckevin.warehousetwin.domain.engine;

import java.util.SplittableRandom;

/**
 * Générateur pseudo-aléatoire à graine : la même graine produit toujours la même suite de tirages,
 * ce qui rend chaque scénario rejouable à l'identique.
 */
public final class RandomSource {

    private final SplittableRandom random;

    public RandomSource(long seed) {
        this.random = new SplittableRandom(seed);
    }

    /** Durée tirée selon une loi exponentielle de moyenne {@code meanSeconds} (au moins 1 seconde). */
    public long exponentialSeconds(double meanSeconds) {
        if (meanSeconds <= 0) {
            throw new IllegalArgumentException("La moyenne doit être strictement positive : " + meanSeconds);
        }
        double u = random.nextDouble();
        return Math.max(1L, Math.round(-meanSeconds * Math.log(1.0 - u)));
    }

    /** Entier uniforme entre {@code min} et {@code max} inclus. */
    public int uniformInt(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min (" + min + ") > max (" + max + ")");
        }
        return min == max ? min : random.nextInt(min, max + 1);
    }
}
