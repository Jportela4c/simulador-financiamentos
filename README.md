# simulador-financiamentos

API REST de simulacao de financiamentos com Quarkus, H2 e precisao financeira usando BigDecimal + HALF_EVEN.

## Requisitos

- Java 25
- Maven Wrapper (`mvnw` ou `mvnw.cmd`)

## Stack

- Quarkus 3.24.5
- Hibernate ORM + Panache
- H2 embutido
- Bean Validation
- OpenAPI/Swagger
- JaCoCo com cobertura minima de 80%

## Endpoints

- `POST /simulacoes`: cria simulacao e retorna memoria de calculo mes a mes
- `GET /simulacoes/{id}`: busca simulacao por id
- `GET /health`: healthcheck simples

Swagger UI:

- `http://localhost:8080/q/swagger-ui`

## Exemplo de payload

```json
{
  "valorInicial": 1000.00,
  "taxaJurosMensal": 1.5,
  "prazoMeses": 12
}
```

## Como executar

Linux/macOS:

```bash
./mvnw quarkus:dev
```

Windows:

```powershell
mvnw.cmd quarkus:dev
```

## Testes e cobertura

Linux/macOS:

```bash
./mvnw clean verify
```

Windows:

```powershell
mvnw.cmd clean verify
```

- O build falha automaticamente se a cobertura ficar abaixo de 80%.
- Relatorio JaCoCo oficial gerado no build Maven: `target/site/jacoco/index.html`
- Use esse relatorio como referencia apos `clean verify`.
