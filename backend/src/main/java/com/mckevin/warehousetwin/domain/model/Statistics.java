package com.mckevin.warehousetwin.domain.model;

import java.util.List;

/** Calculs statistiques sur des durées exprimées en secondes, restituées en minutes. */
final class Statistics {

    private Statistics() {
    }

    static double meanMinutes(List<Long> seconds) {
        if (seconds.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (long s : seconds) {
            sum += s;
        }
        return round2(sum / seconds.size() / 60.0);
    }

    static double maxMinutes(List<Long> seconds) {
        long max = 0;
        for (long s : seconds) {
            max = Math.max(max, s);
        }
        return round2(max / 60.0);
    }

    /** Percentile par la méthode du rang le plus proche. */
    static double percentileMinutes(List<Long> seconds, int percentile) {
        if (seconds.isEmpty()) {
            return 0.0;
        }
        long[] sorted = seconds.stream().mapToLong(Long::longValue).sorted().toArray();
        int rank = (int) Math.ceil(percentile / 100.0 * sorted.length);
        return round2(sorted[Math.max(0, rank - 1)] / 60.0);
    }

    static double ratio(double busy, double available) {
        return available <= 0 ? 0.0 : round4(busy / available);
    }

    static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    static double round4(double value) {
        return Math.round(value * 10_000.0) / 10_000.0;
    }
}
