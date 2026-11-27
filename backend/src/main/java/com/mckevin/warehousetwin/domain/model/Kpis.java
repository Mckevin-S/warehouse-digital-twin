package com.mckevin.warehousetwin.domain.model;

/**
 * Indicateurs de performance d'une exécution. Les durées sont en minutes, les taux entre 0 et 1.
 */
public record Kpis(
        int trucksArrived,
        int trucksUnloaded,
        int trucksWaitingAtEnd,
        double averageTruckWaitMinutes,
        double p95TruckWaitMinutes,
        double maxTruckWaitMinutes,
        double dockUtilization,
        int palletsReceived,
        int palletsRefused,
        double averageStock,
        int maxStock,
        int finalStock,
        int ordersReceived,
        int ordersShipped,
        int ordersBacklogAtEnd,
        int palletsShipped,
        double averageOrderLeadTimeMinutes,
        double p95OrderLeadTimeMinutes,
        double pickerUtilization,
        double serviceLevel) {
}
