package com.mckevin.warehousetwin.domain.engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventSchedulerTest {

    @Test
    @DisplayName("les événements s'exécutent dans l'ordre chronologique et l'horloge avance par sauts")
    void runsEventsInChronologicalOrder() {
        EventScheduler scheduler = new EventScheduler();
        List<String> log = new ArrayList<>();
        scheduler.schedule(30, s -> log.add("B@" + s.now()));
        scheduler.schedule(10, s -> log.add("A@" + s.now()));
        scheduler.schedule(50, s -> log.add("C@" + s.now()));

        scheduler.runUntil(100);

        assertThat(log).containsExactly("A@10", "B@30", "C@50");
        assertThat(scheduler.now()).isEqualTo(100);
        assertThat(scheduler.processedEvents()).isEqualTo(3);
    }

    @Test
    @DisplayName("deux événements au même instant s'exécutent dans l'ordre de planification")
    void keepsInsertionOrderForSimultaneousEvents() {
        EventScheduler scheduler = new EventScheduler();
        List<String> log = new ArrayList<>();
        for (String name : List.of("premier", "deuxième", "troisième")) {
            scheduler.schedule(5, s -> log.add(name));
        }

        scheduler.runUntil(5);

        assertThat(log).containsExactly("premier", "deuxième", "troisième");
    }

    @Test
    @DisplayName("un événement peut en planifier d'autres, relatifs à l'instant courant")
    void eventsCanScheduleFollowUps() {
        EventScheduler scheduler = new EventScheduler();
        List<Long> times = new ArrayList<>();
        SimulationEvent[] tick = new SimulationEvent[1];
        tick[0] = s -> {
            times.add(s.now());
            s.schedule(20, tick[0]);
        };
        scheduler.schedule(0, tick[0]);

        scheduler.runUntil(70);

        assertThat(times).containsExactly(0L, 20L, 40L, 60L);
        assertThat(scheduler.pendingEvents()).isEqualTo(1);
    }

    @Test
    @DisplayName("les événements prévus après la limite restent en attente, celui prévu pile à la limite s'exécute")
    void stopsAtTheLimitInclusive() {
        EventScheduler scheduler = new EventScheduler();
        List<Long> times = new ArrayList<>();
        scheduler.schedule(100, s -> times.add(s.now()));
        scheduler.schedule(101, s -> times.add(s.now()));

        scheduler.runUntil(100);

        assertThat(times).containsExactly(100L);
        assertThat(scheduler.pendingEvents()).isEqualTo(1);
    }

    @Test
    @DisplayName("refuse un délai négatif et une fin antérieure à l'instant courant")
    void rejectsInvalidArguments() {
        EventScheduler scheduler = new EventScheduler();
        assertThatThrownBy(() -> scheduler.schedule(-1, s -> { }))
                .isInstanceOf(IllegalArgumentException.class);
        scheduler.runUntil(10);
        assertThatThrownBy(() -> scheduler.runUntil(5))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
