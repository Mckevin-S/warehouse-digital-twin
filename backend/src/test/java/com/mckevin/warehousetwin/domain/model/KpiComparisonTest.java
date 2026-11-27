package com.mckevin.warehousetwin.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class KpiComparisonTest {

    private static Kpis kpis(double truckWait, double dockUse, int refused, int shipped, double service) {
        return new Kpis(10, 9, 1, truckWait, truckWait * 2, truckWait * 3, dockUse, 100, refused, 50.0, 80, 40,
                30, shipped, 2, 60, 45.0, 90.0, 0.5, service);
    }

    @Test
    @DisplayName("chaque écart reçoit un verdict selon le sens d'amélioration de l'indicateur")
    void verdictsFollowDirection() {
        Map<String, KpiComparison.Difference> d = byKey(KpiComparison.compare(
                kpis(20.0, 0.60, 5, 25, 0.80),
                kpis(12.5, 0.75, 5, 22, 0.90)));

        assertThat(d.get("averageTruckWaitMinutes").verdict()).isEqualTo(KpiComparison.Verdict.IMPROVED);
        assertThat(d.get("averageTruckWaitMinutes").delta()).isEqualTo(-7.5);
        assertThat(d.get("dockUtilization").a()).isEqualTo(60.0);
        assertThat(d.get("dockUtilization").b()).isEqualTo(75.0);
        assertThat(d.get("dockUtilization").verdict()).isEqualTo(KpiComparison.Verdict.IMPROVED);
        assertThat(d.get("palletsRefused").verdict()).isEqualTo(KpiComparison.Verdict.UNCHANGED);
        assertThat(d.get("ordersShipped").verdict()).isEqualTo(KpiComparison.Verdict.WORSENED);
        assertThat(d.get("serviceLevel").delta()).isEqualTo(10.0);
        assertThat(d.get("serviceLevel").unit()).isEqualTo("%");
    }

    @Test
    @DisplayName("comparer une exécution à elle-même ne montre aucun écart")
    void selfComparisonIsUnchanged() {
        Kpis k = kpis(10, 0.5, 3, 20, 0.95);
        assertThat(KpiComparison.compare(k, k)).hasSize(10)
                .allSatisfy(diff -> assertThat(diff.verdict()).isEqualTo(KpiComparison.Verdict.UNCHANGED));
    }

    @Test
    @DisplayName("une hausse d'un indicateur « plus bas = mieux » est une dégradation")
    void increaseOfLowerIsBetterIsWorse() {
        Map<String, KpiComparison.Difference> d = byKey(KpiComparison.compare(kpis(5, 0.5, 0, 20, 1), kpis(9, 0.5, 4, 20, 1)));
        assertThat(d.get("averageTruckWaitMinutes").verdict()).isEqualTo(KpiComparison.Verdict.WORSENED);
        assertThat(d.get("palletsRefused").verdict()).isEqualTo(KpiComparison.Verdict.WORSENED);
    }

    private static Map<String, KpiComparison.Difference> byKey(List<KpiComparison.Difference> differences) {
        return differences.stream().collect(Collectors.toMap(KpiComparison.Difference::key, Function.identity()));
    }
}
