package com.mckevin.warehousetwin.domain.model;

import com.mckevin.warehousetwin.domain.engine.EventScheduler;
import com.mckevin.warehousetwin.domain.engine.RandomSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Jumeau numérique d'un entrepôt logistique, simulé par événements discrets.
 *
 * <p>Flux modélisés :</p>
 * <ul>
 *   <li><b>Réception</b> : des camions arrivent (loi exponentielle), attendent un quai libre (file FIFO),
 *   puis sont déchargés palette par palette. À la fin du déchargement, les palettes entrent en stock
 *   dans la limite de la capacité ; le surplus est refusé.</li>
 *   <li><b>Expédition</b> : des commandes arrivent (loi exponentielle) dans un carnet FIFO. Un préparateur libre
 *   prend la plus ancienne commande dès que le stock la couvre ; les palettes sont réservées au démarrage
 *   de la préparation et expédiées à la fin.</li>
 * </ul>
 *
 * <p>Une instance correspond à une seule exécution : utiliser {@link #run(ScenarioParameters)}.</p>
 */
public final class WarehouseSimulation {

    /** Intervalle entre deux relevés de la courbe d'état. */
    public static final int SAMPLE_INTERVAL_MINUTES = 15;
    /** Délai cible entre l'arrivée d'une commande et son expédition, pour le taux de service. */
    public static final int SERVICE_TARGET_MINUTES = 240;

    private record Truck(long arrivalTime, int pallets) { }

    private record Order(long arrivalTime, int pallets) { }

    private final ScenarioParameters p;
    private final RandomSource random;
    private final EventScheduler scheduler = new EventScheduler();
    private final long end;

    private final Deque<Truck> waitingTrucks = new ArrayDeque<>();
    private final Deque<Order> backlog = new ArrayDeque<>();
    private int busyDocks;
    private int busyPickers;
    private int stock;

    private int trucksArrived;
    private int trucksUnloaded;
    private int palletsReceived;
    private int palletsRefused;
    private int ordersReceived;
    private int ordersShipped;
    private int ordersShippedOnTime;
    private int palletsShipped;
    private int maxStock;
    private double stockTimeIntegral;
    private long lastStockChange;
    private double dockBusySeconds;
    private double pickerBusySeconds;
    private final List<Long> truckWaits = new ArrayList<>();
    private final List<Long> orderLeadTimes = new ArrayList<>();
    private final List<TimelinePoint> timeline = new ArrayList<>();

    private WarehouseSimulation(ScenarioParameters parameters) {
        this.p = parameters;
        this.random = new RandomSource(parameters.seed());
        this.end = parameters.durationSeconds();
        this.stock = parameters.initialStock();
        this.maxStock = stock;
    }

    /** Exécute le scénario et renvoie ses indicateurs. Deux appels avec les mêmes paramètres donnent le même résultat. */
    public static SimulationResult run(ScenarioParameters parameters) {
        return new WarehouseSimulation(parameters).execute();
    }

    private SimulationResult execute() {
        scheduler.schedule(random.exponentialSeconds(minutes(p.truckInterarrivalMinutes())), s -> truckArrives());
        scheduler.schedule(random.exponentialSeconds(minutes(p.orderInterarrivalMinutes())), s -> orderArrives());
        scheduler.schedule(0, s -> sample());
        scheduler.runUntil(end);
        changeStock(0); // clôt l'intégrale du stock à la fin
        return new SimulationResult(kpis(), timeline, scheduler.processedEvents());
    }

    // ---------- Réception ----------

    private void truckArrives() {
        trucksArrived++;
        Truck truck = new Truck(scheduler.now(), random.uniformInt(p.palletsPerTruckMin(), p.palletsPerTruckMax()));
        if (busyDocks < p.docks()) {
            startUnloading(truck);
        } else {
            waitingTrucks.addLast(truck);
        }
        scheduler.schedule(random.exponentialSeconds(minutes(p.truckInterarrivalMinutes())), s -> truckArrives());
    }

    private void startUnloading(Truck truck) {
        busyDocks++;
        truckWaits.add(scheduler.now() - truck.arrivalTime());
        long duration = Math.max(1L, Math.round(truck.pallets() * minutes(p.unloadMinutesPerPallet())));
        dockBusySeconds += busyUntilEnd(duration);
        scheduler.schedule(duration, s -> unloadingDone(truck));
    }

    private void unloadingDone(Truck truck) {
        trucksUnloaded++;
        int accepted = Math.min(truck.pallets(), p.storageCapacity() - stock);
        palletsReceived += accepted;
        palletsRefused += truck.pallets() - accepted;
        changeStock(accepted);
        busyDocks--;
        if (!waitingTrucks.isEmpty()) {
            startUnloading(waitingTrucks.pollFirst());
        }
        startPickingWhilePossible();
    }

    // ---------- Expédition ----------

    private void orderArrives() {
        ordersReceived++;
        backlog.addLast(new Order(scheduler.now(), random.uniformInt(p.palletsPerOrderMin(), p.palletsPerOrderMax())));
        startPickingWhilePossible();
        scheduler.schedule(random.exponentialSeconds(minutes(p.orderInterarrivalMinutes())), s -> orderArrives());
    }

    private void startPickingWhilePossible() {
        while (busyPickers < p.pickers() && !backlog.isEmpty() && backlog.peekFirst().pallets() <= stock) {
            Order order = backlog.pollFirst();
            busyPickers++;
            changeStock(-order.pallets());
            long duration = Math.max(1L, Math.round(order.pallets() * minutes(p.pickMinutesPerPallet())));
            pickerBusySeconds += busyUntilEnd(duration);
            scheduler.schedule(duration, s -> pickingDone(order));
        }
    }

    private void pickingDone(Order order) {
        busyPickers--;
        ordersShipped++;
        palletsShipped += order.pallets();
        long leadTime = scheduler.now() - order.arrivalTime();
        orderLeadTimes.add(leadTime);
        if (leadTime <= SERVICE_TARGET_MINUTES * 60L) {
            ordersShippedOnTime++;
        }
        startPickingWhilePossible();
    }

    // ---------- Mesures ----------

    private void sample() {
        timeline.add(new TimelinePoint((int) (scheduler.now() / 60), stock, waitingTrucks.size(), busyDocks,
                backlog.size(), busyPickers));
        if (scheduler.now() + SAMPLE_INTERVAL_MINUTES * 60L <= end) {
            scheduler.schedule(SAMPLE_INTERVAL_MINUTES * 60L, s -> sample());
        }
    }

    private void changeStock(int delta) {
        long now = scheduler.now();
        stockTimeIntegral += (double) stock * (now - lastStockChange);
        lastStockChange = now;
        stock += delta;
        maxStock = Math.max(maxStock, stock);
    }

    /** Part d'une activité de durée {@code duration}, commencée maintenant, qui tombe avant la fin de la simulation. */
    private long busyUntilEnd(long duration) {
        return Math.min(duration, end - scheduler.now());
    }

    private Kpis kpis() {
        long overdueBacklog = backlog.stream()
                .filter(o -> end - o.arrivalTime() > SERVICE_TARGET_MINUTES * 60L)
                .count();
        long decided = ordersShipped + overdueBacklog;
        double serviceLevel = decided == 0 ? 1.0 : (double) ordersShippedOnTime / decided;
        return new Kpis(
                trucksArrived,
                trucksUnloaded,
                waitingTrucks.size(),
                Statistics.meanMinutes(truckWaits),
                Statistics.percentileMinutes(truckWaits, 95),
                Statistics.maxMinutes(truckWaits),
                Statistics.ratio(dockBusySeconds, (double) p.docks() * end),
                palletsReceived,
                palletsRefused,
                Statistics.round2(stockTimeIntegral / end),
                maxStock,
                stock,
                ordersReceived,
                ordersShipped,
                backlog.size(),
                palletsShipped,
                Statistics.meanMinutes(orderLeadTimes),
                Statistics.percentileMinutes(orderLeadTimes, 95),
                Statistics.ratio(pickerBusySeconds, (double) p.pickers() * end),
                Statistics.round4(serviceLevel));
    }

    private static double minutes(double value) {
        return value * 60.0;
    }
}
