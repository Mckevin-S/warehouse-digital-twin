package com.mckevin.warehousetwin.domain.model;

import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * Compare les indicateurs de deux exécutions : pour chacun, l'écart et le sens de l'amélioration.
 */
public final class KpiComparison {

    /** Sens dans lequel un indicateur s'améliore. */
    public enum Better { LOWER, HIGHER, NONE }

    /**
     * Verdict de l'écart entre la référence (A) et la variante (B). {@code CHANGED} qualifie un indicateur
     * sans sens d'amélioration : un taux d'occupation plus bas n'est ni meilleur ni pire en soi.
     */
    public enum Verdict { IMPROVED, WORSENED, UNCHANGED, CHANGED }

    public record Difference(String key, String label, String unit, double a, double b, double delta, Verdict verdict) { }

    private record Indicator(String key, String label, String unit, Better better, ToDoubleFunction<Kpis> value) { }

    private static final List<Indicator> INDICATORS = List.of(
            new Indicator("averageTruckWaitMinutes", "Attente moyenne des camions", "min", Better.LOWER, Kpis::averageTruckWaitMinutes),
            new Indicator("p95TruckWaitMinutes", "Attente des camions (95e centile)", "min", Better.LOWER, Kpis::p95TruckWaitMinutes),
            new Indicator("dockUtilization", "Occupation des quais", "%", Better.NONE, k -> k.dockUtilization() * 100),
            new Indicator("palletsRefused", "Palettes refusées", "palettes", Better.LOWER, Kpis::palletsRefused),
            new Indicator("averageStock", "Stock moyen", "palettes", Better.NONE, Kpis::averageStock),
            new Indicator("ordersShipped", "Commandes expédiées", "commandes", Better.HIGHER, Kpis::ordersShipped),
            new Indicator("ordersBacklogAtEnd", "Commandes en attente à la fin", "commandes", Better.LOWER, Kpis::ordersBacklogAtEnd),
            new Indicator("averageOrderLeadTimeMinutes", "Délai moyen de commande", "min", Better.LOWER, Kpis::averageOrderLeadTimeMinutes),
            new Indicator("pickerUtilization", "Occupation des préparateurs", "%", Better.NONE, k -> k.pickerUtilization() * 100),
            new Indicator("serviceLevel", "Taux de service (≤ 4 h)", "%", Better.HIGHER, k -> k.serviceLevel() * 100));

    /** Écart en dessous duquel deux valeurs sont considérées comme égales. */
    private static final double TOLERANCE = 1e-9;

    private KpiComparison() {
    }

    public static List<Difference> compare(Kpis a, Kpis b) {
        return INDICATORS.stream().map(i -> {
            double va = Statistics.round2(i.value().applyAsDouble(a));
            double vb = Statistics.round2(i.value().applyAsDouble(b));
            double delta = Statistics.round2(vb - va);
            return new Difference(i.key(), i.label(), i.unit(), va, vb, delta, verdict(delta, i.better()));
        }).toList();
    }

    private static Verdict verdict(double delta, Better better) {
        if (Math.abs(delta) < TOLERANCE) {
            return Verdict.UNCHANGED;
        }
        if (better == Better.NONE) {
            return Verdict.CHANGED;
        }
        boolean higherIsBetter = better == Better.HIGHER;
        return (delta > 0) == higherIsBetter ? Verdict.IMPROVED : Verdict.WORSENED;
    }
}
