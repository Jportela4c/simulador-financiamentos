package com.simulador.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class SimulacaoResourceTest {

    @Test
    void shouldCreateSimulationAndReturn201WithLocation() {
        io.restassured.path.json.JsonPath json = given()
                .contentType(ContentType.JSON)
                .body(validPayload())
                .when().post("/simulacoes")
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("id", notNullValue())
                .body("memoriaCalculo.size()", equalTo(12))
                .body("memoriaCalculo[0].mes", equalTo(1))
                .body("memoriaCalculo[1].mes", equalTo(2))
                .body("memoriaCalculo[11].mes", equalTo(12))
                .extract().jsonPath();

        assertBigDecimalEquals("1195.62", json.get("valorTotalFinal").toString());
        assertBigDecimalEquals("195.62", json.get("valorTotalJuros").toString());
        assertBigDecimalEquals("1000.00", json.get("memoriaCalculo[0].saldoInicial").toString());
        assertBigDecimalEquals("15.00", json.get("memoriaCalculo[0].valorJuros").toString());
        assertBigDecimalEquals("1015.00", json.get("memoriaCalculo[0].saldoFinal").toString());
        assertBigDecimalEquals("1015.00", json.get("memoriaCalculo[1].saldoInicial").toString());
        assertBigDecimalEquals("15.22", json.get("memoriaCalculo[1].valorJuros").toString());
        assertBigDecimalEquals("1030.22", json.get("memoriaCalculo[1].saldoFinal").toString());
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
    void shouldReturn400WhenValorInicialIsZero() {
        Map<String, Object> payload = validPayload();
        payload.put("valorInicial", BigDecimal.ZERO);

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400)
                .body("status", equalTo(400));
    }

    @Test
    void shouldReturn400WhenValorInicialIsNegative() {
        Map<String, Object> payload = validPayload();
        payload.put("valorInicial", new BigDecimal("-10"));

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400)
                .body("status", equalTo(400));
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
                .statusCode(400)
                .body("status", equalTo(400));
    }

    @Test
    void shouldCreateSimulationWhenTaxaJurosIsZero() {
        Map<String, Object> payload = validPayload();
        payload.put("taxaJurosMensal", BigDecimal.ZERO);

        io.restassured.path.json.JsonPath json = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(201)
                .body("memoriaCalculo.size()", equalTo(12))
                .extract().jsonPath();

        assertBigDecimalEquals("1000.00", json.get("valorTotalFinal").toString());
        assertBigDecimalEquals("0.00", json.get("valorTotalJuros").toString());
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
                .statusCode(400)
                .body("status", equalTo(400));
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
                .statusCode(400)
                .body("status", equalTo(400));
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
                .statusCode(400)
                .body("status", equalTo(400));
    }

    @Test
    void shouldReturn400ForEmptyBody() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when().post("/simulacoes")
                .then()
                .statusCode(400)
                .body("status", equalTo(400));
    }

    @Test
    void shouldReturn404ForUnknownId() {
        given()
                .when().get("/simulacoes/{id}", 999999)
                .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("mensagem", equalTo("Simulacao nao encontrada"));
    }

    @Test
    void shouldReturn400WhenValorInicialHasMoreThanTwoDecimalPlaces() {
        Map<String, Object> payload = validPayload();
        payload.put("valorInicial", new BigDecimal("1000.005"));

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/simulacoes")
                .then()
                .statusCode(400)
                .body("status", equalTo(400));
    }

    private Map<String, Object> validPayload() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("valorInicial", new BigDecimal("1000.00"));
        payload.put("taxaJurosMensal", new BigDecimal("1.5"));
        payload.put("prazoMeses", 12);
        return payload;
    }

    private static void assertBigDecimalEquals(String esperado, String atual) {
        org.junit.jupiter.api.Assertions.assertEquals(0,
                new BigDecimal(esperado).compareTo(new BigDecimal(atual)));
    }
}

