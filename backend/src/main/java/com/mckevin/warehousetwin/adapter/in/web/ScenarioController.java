package com.mckevin.warehousetwin.adapter.in.web;

import com.mckevin.warehousetwin.adapter.in.web.ApiDtos.RunDetail;
import com.mckevin.warehousetwin.adapter.in.web.ApiDtos.RunSummary;
import com.mckevin.warehousetwin.adapter.in.web.ApiDtos.ScenarioView;
import com.mckevin.warehousetwin.application.port.in.ManageScenarios;
import com.mckevin.warehousetwin.application.port.in.RunSimulations;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/scenarios")
@Tag(name = "Scénarios", description = "Configurations d'entrepôt et leurs exécutions")
class ScenarioController {

    private final ManageScenarios scenarios;
    private final RunSimulations simulations;

    ScenarioController(ManageScenarios scenarios, RunSimulations simulations) {
        this.scenarios = scenarios;
        this.simulations = simulations;
    }

    @GetMapping
    @Operation(summary = "Lister les scénarios, du plus récent au plus ancien")
    List<ScenarioView> list() {
        return scenarios.scenarios().stream().map(ScenarioView::of).toList();
    }

    @PostMapping
    @Operation(summary = "Créer un scénario")
    ResponseEntity<ScenarioView> create(@Valid @RequestBody ScenarioRequest request) {
        ScenarioView created = ScenarioView.of(
                scenarios.create(request.name(), request.description(), request.parameters().toDomain()));
        return ResponseEntity.created(URI.create("/api/scenarios/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un scénario")
    ScenarioView get(@PathVariable UUID id) {
        return ScenarioView.of(scenarios.scenario(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un scénario (les exécutions passées gardent leurs paramètres)")
    ScenarioView update(@PathVariable UUID id, @Valid @RequestBody ScenarioRequest request) {
        return ScenarioView.of(scenarios.update(id, request.name(), request.description(), request.parameters().toDomain()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un scénario et ses exécutions")
    void delete(@PathVariable UUID id) {
        scenarios.delete(id);
    }

    @PostMapping("/{id}/runs")
    @Operation(summary = "Exécuter le scénario")
    ResponseEntity<RunDetail> run(@PathVariable UUID id) {
        RunDetail run = RunDetail.of(simulations.run(id));
        return ResponseEntity.created(URI.create("/api/runs/" + run.id())).body(run);
    }

    @GetMapping("/{id}/runs")
    @Operation(summary = "Lister les exécutions du scénario, de la plus récente à la plus ancienne")
    List<RunSummary> runs(@PathVariable UUID id) {
        return simulations.runsOf(id).stream().map(RunSummary::of).toList();
    }
}
