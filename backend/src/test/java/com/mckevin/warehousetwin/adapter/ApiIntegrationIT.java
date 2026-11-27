package com.mckevin.warehousetwin.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Parcours complet sur une vraie base PostgreSQL : migrations, API REST, persistance JSON. */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegrationIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    TestRestTemplate http;

    @Autowired
    ObjectMapper mapper;

    @Test
    @DisplayName("les trois scénarios de démonstration sont chargés par les migrations")
    void demoScenariosAreLoaded() {
        JsonNode scenarios = getJson("/api/scenarios");
        assertThat(scenarios).extracting(s -> s.get("name").asText())
                .contains("Journée de référence", "Pic de fin d'année", "Pic avec renforts");
    }

    @Test
    @DisplayName("créer, exécuter, rejouer, comparer puis supprimer un scénario")
    void fullLifecycle() throws Exception {
        ResponseEntity<JsonNode> created = post("/api/scenarios", scenarioBody("Parcours IT " + UUID.randomUUID(), 3));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String id = created.getBody().get("id").asText();
        assertThat(created.getHeaders().getLocation()).hasToString("/api/scenarios/" + id);

        ResponseEntity<JsonNode> run1 = post("/api/scenarios/" + id + "/runs", null);
        ResponseEntity<JsonNode> run2 = post("/api/scenarios/" + id + "/runs", null);
        assertThat(run1.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        JsonNode detail = getJson("/api/runs/" + run1.getBody().get("id").asText());
        assertThat(detail.get("kpis").get("trucksArrived").asInt()).isPositive();
        assertThat(detail.get("timeline").size()).isEqualTo(24 * 4 + 1);
        assertThat(run2.getBody().get("kpis")).isEqualTo(run1.getBody().get("kpis"));

        JsonNode runs = getJson("/api/scenarios/" + id + "/runs");
        assertThat(runs.size()).isEqualTo(2);
        assertThat(runs.get(0).get("id").asText()).isEqualTo(run2.getBody().get("id").asText());

        JsonNode comparison = getJson("/api/runs/compare?reference=" + run1.getBody().get("id").asText()
                + "&variant=" + run2.getBody().get("id").asText());
        assertThat(comparison.size()).isEqualTo(10);
        assertThat(comparison).allSatisfy(d -> assertThat(d.get("verdict").asText()).isEqualTo("UNCHANGED"));

        ResponseEntity<Void> deleted = http.exchange("/api/scenarios/" + id, HttpMethod.DELETE, null, Void.class);
        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(http.getForEntity("/api/runs/" + run1.getBody().get("id").asText(), String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("modifier un scénario ne change pas une exécution passée")
    void updateKeepsPastRuns() throws Exception {
        String name = "Modifiable " + UUID.randomUUID();
        String id = post("/api/scenarios", scenarioBody(name, 2)).getBody().get("id").asText();
        String runId = post("/api/scenarios/" + id + "/runs", null).getBody().get("id").asText();

        ResponseEntity<JsonNode> updated = exchange("/api/scenarios/" + id, HttpMethod.PUT, scenarioBody(name, 5));

        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody().get("parameters").get("docks").asInt()).isEqualTo(5);
        assertThat(getJson("/api/runs/" + runId).get("parameters").get("docks").asInt()).isEqualTo(2);
    }

    @Test
    @DisplayName("un scénario incohérent est refusé avec la liste des erreurs, en français")
    void invalidScenarioIsRejected() throws Exception {
        ObjectNode body = scenarioBody("Invalide", 0);
        ((ObjectNode) body.get("parameters")).put("pickers", 0);

        ResponseEntity<JsonNode> response = post("/api/scenarios", body);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("errors")).extracting(JsonNode::asText)
                .containsExactlyInAnyOrder("Il faut au moins un quai.", "Il faut au moins un préparateur.");
    }

    @Test
    @DisplayName("un champ manquant, un nom en double ou un identifiant inconnu donnent 400, 409 et 404")
    void errorStatuses() throws Exception {
        ObjectNode missing = scenarioBody("Incomplet", 3);
        ((ObjectNode) missing.get("parameters")).remove("seed");
        ResponseEntity<JsonNode> badRequest = post("/api/scenarios", missing);
        assertThat(badRequest.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(badRequest.getBody().get("errors").get(0).asText()).isEqualTo("Le champ « seed » est obligatoire.");

        ResponseEntity<JsonNode> conflict = post("/api/scenarios", scenarioBody("journée de référence", 3));
        assertThat(conflict.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        assertThat(http.getForEntity("/api/scenarios/" + UUID.randomUUID(), String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(http.getForEntity("/api/scenarios/pas-un-uuid", String.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private ObjectNode scenarioBody(String name, int docks) throws Exception {
        return (ObjectNode) mapper.readTree("""
                {"name": "%s", "description": "Scénario de test",
                 "parameters": {"durationHours": 24, "docks": %d, "storageCapacity": 600, "initialStock": 200,
                   "pickers": 4, "truckInterarrivalMinutes": 40, "palletsPerTruckMin": 10, "palletsPerTruckMax": 26,
                   "unloadMinutesPerPallet": 2.5, "orderInterarrivalMinutes": 12, "palletsPerOrderMin": 1,
                   "palletsPerOrderMax": 6, "pickMinutesPerPallet": 6, "seed": 2027}}
                """.formatted(name, docks));
    }

    private JsonNode getJson(String path) {
        ResponseEntity<JsonNode> response = http.getForEntity(path, JsonNode.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    private ResponseEntity<JsonNode> post(String path, Object body) {
        return exchange(path, HttpMethod.POST, body);
    }

    private ResponseEntity<JsonNode> exchange(String path, HttpMethod method, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return http.exchange(path, method, new HttpEntity<>(body, headers), JsonNode.class);
    }
}
