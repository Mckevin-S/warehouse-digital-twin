package com.mckevin.warehousetwin.domain.engine;

/** Un événement de la simulation : il s'exécute à son instant et peut en planifier d'autres. */
@FunctionalInterface
public interface SimulationEvent {
    void fire(EventScheduler scheduler);
}
