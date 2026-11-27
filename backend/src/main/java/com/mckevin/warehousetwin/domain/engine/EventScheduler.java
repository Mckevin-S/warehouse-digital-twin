package com.mckevin.warehousetwin.domain.engine;

import java.util.Objects;
import java.util.PriorityQueue;

/**
 * Moteur de simulation à événements discrets.
 *
 * <p>Le temps avance par sauts, d'un événement au suivant. Deux événements prévus au même instant
 * s'exécutent dans l'ordre où ils ont été planifiés : l'exécution est donc entièrement déterministe.
 * Le temps est exprimé en secondes depuis le début de la simulation.</p>
 */
public final class EventScheduler {

    private record Scheduled(long time, long sequence, SimulationEvent event) implements Comparable<Scheduled> {
        @Override
        public int compareTo(Scheduled other) {
            int byTime = Long.compare(time, other.time);
            return byTime != 0 ? byTime : Long.compare(sequence, other.sequence);
        }
    }

    private final PriorityQueue<Scheduled> queue = new PriorityQueue<>();
    private long now;
    private long nextSequence;
    private long processedEvents;

    /** Instant courant, en secondes. */
    public long now() {
        return now;
    }

    /** Nombre d'événements exécutés depuis le début. */
    public long processedEvents() {
        return processedEvents;
    }

    /** Nombre d'événements encore en attente. */
    public int pendingEvents() {
        return queue.size();
    }

    /** Planifie un événement après un délai (en secondes, positif ou nul). */
    public void schedule(long delaySeconds, SimulationEvent event) {
        if (delaySeconds < 0) {
            throw new IllegalArgumentException("Le délai ne peut pas être négatif : " + delaySeconds);
        }
        Objects.requireNonNull(event, "event");
        queue.add(new Scheduled(now + delaySeconds, nextSequence++, event));
    }

    /**
     * Exécute les événements jusqu'à l'instant {@code endTime} inclus, puis place l'horloge sur {@code endTime}.
     * Les événements prévus après cette limite restent en attente.
     */
    public void runUntil(long endTime) {
        if (endTime < now) {
            throw new IllegalArgumentException("La fin (" + endTime + ") précède l'instant courant (" + now + ")");
        }
        while (!queue.isEmpty() && queue.peek().time() <= endTime) {
            Scheduled next = queue.poll();
            now = next.time();
            processedEvents++;
            next.event().fire(this);
        }
        now = endTime;
    }
}
