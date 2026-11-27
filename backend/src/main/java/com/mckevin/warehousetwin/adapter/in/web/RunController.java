package com.mckevin.warehousetwin.adapter.in.web;

import com.mckevin.warehousetwin.adapter.in.web.ApiDtos.RunDetail;
import com.mckevin.warehousetwin.application.port.in.RunSimulations;
import com.mckevin.warehousetwin.domain.model.KpiComparison;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/runs")
@Tag(name = "Exécutions", description = "Résultats de simulation et comparaisons")
class RunController {

    private final RunSimulations simulations;

    RunController(RunSimulations simulations) {
        this.simulations = simulations;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une exécution, avec sa courbe d'état")
    RunDetail get(@PathVariable UUID id) {
        return RunDetail.of(simulations.runById(id));
    }

    @GetMapping("/compare")
    @Operation(summary = "Comparer une variante à une référence, indicateur par indicateur")
    List<KpiComparison.Difference> compare(@RequestParam UUID reference, @RequestParam UUID variant) {
        return simulations.compare(reference, variant);
    }
}
