package com.simulador.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class SimulacaoResourceTest {

    @Test
    void shouldCreateSimulationAndReturn201WithLocation() {
        Float valorTotalFinal = given()
                .contentType(ContentType.JSON)
                .body(validPayload())
                .when().post("/simulacoes")
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("id", notNullValue())
                .extract().path("valorTotalFinal");

        org.junit.jupiter.api.Assertions.assertEquals(1195.62d, valorTotalFinal.doubleValue(), 0.005d);
    }

    @Test
    void shouldGetSimulationByExistingId() {
        Integer id = given()
                .contentType(ContentType.JSON)
                .body(validPayload())
                .when().post("/simulacoes")
                .then()
                .statusCode(201)
                .extract().path("id");

        given()
                .when().get("/simulacoes/{id}", id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("memoriaCalculo.size()", equalTo(12));
    }

    @Test
    void shouldGetSimulationWithTwelveMonthsMemory() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("valorInicial", 1000.00);
        payload.put("taxaJurosMensal", 1.5);
        payload.put("prazoMeses", 12);

        Integer id = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(201)
                .extract().path("id");

        given()
                .when().get("/simulacoes/{id}", id)
                .then()
                .statusCode(200)
                .body("memoriaCalculo.size()", equalTo(12));
    }

    @Test
    void shouldReturn400WhenValorInicialIsZero() {
        Map<String, Object> payload = validPayload();
        payload.put("valorInicial", 0);

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn400WhenValorInicialIsNegative() {
        Map<String, Object> payload = validPayload();
        payload.put("valorInicial", -10);

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn400WhenValorInicialIsMissing() {
        Map<String, Object> payload = validPayload();
        payload.remove("valorInicial");

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn400WhenTaxaJurosIsZero() {
        Map<String, Object> payload = validPayload();
        payload.put("taxaJurosMensal", 0);

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn400WhenTaxaJurosIsMissing() {
        Map<String, Object> payload = validPayload();
        payload.remove("taxaJurosMensal");

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn400WhenPrazoIsZero() {
        Map<String, Object> payload = validPayload();
        payload.put("prazoMeses", 0);

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn400WhenPrazoIsMissing() {
        Map<String, Object> payload = validPayload();
        payload.remove("prazoMeses");

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn400ForEmptyBody() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when().post("/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn404ForUnknownId() {
        given()
                .when().get("/simulacoes/{id}", 999999)
                .then()
                .statusCode(404);
    }

    private Map<String, Object> validPayload() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("valorInicial", 1000.00);
        payload.put("taxaJurosMensal", 1.5);
        payload.put("prazoMeses", 12);
        return payload;
    }
}

