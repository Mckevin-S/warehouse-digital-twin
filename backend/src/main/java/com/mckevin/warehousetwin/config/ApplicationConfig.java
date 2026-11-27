package com.mckevin.warehousetwin.config;

import com.mckevin.warehousetwin.application.ScenarioService;
import com.mckevin.warehousetwin.application.SimulationService;
import com.mckevin.warehousetwin.application.port.out.RunRepository;
import com.mckevin.warehousetwin.application.port.out.ScenarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.UUID;

/** Assemble l'hexagone : les cas d'usage reçoivent leurs adaptateurs ici. */
@Configuration(proxyBeanMethods = false)
public class ApplicationConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    ScenarioService scenarioService(ScenarioRepository scenarios, Clock clock) {
        return new ScenarioService(scenarios, clock, UUID::randomUUID);
    }

    @Bean
    SimulationService simulationService(ScenarioRepository scenarios, RunRepository runs, Clock clock) {
        return new SimulationService(scenarios, runs, clock, UUID::randomUUID);
    }
}
