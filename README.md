# Financial Risk and Compliance Backend (Spring Boot)

[![CI](https://github.com/SameeulKhondokerJisan/ai-financial-risk-compliance-system/actions/workflows/ci.yml/badge.svg)](https://github.com/SameeulKhondokerJisan/ai-financial-risk-compliance-system/actions/workflows/ci.yml)

A Spring Boot REST API that stores customers and transactions in MySQL, flags high-value transactions and raises fraud alerts for them, scores the risk of an amount, and records AML compliance reports. Built as a university backend project to practise a layered Spring architecture.

## Tech stack

Java 17, Spring Boot 4.2 (Web MVC, Data JPA, Validation), MySQL, Lombok, springdoc-openapi, Maven; H2 and JUnit 5 for tests.

## What the API does

| Endpoint | Behaviour |
|---|---|
| `POST /customers`, `GET /customers` | Create and list customers |
| `POST /transactions`, `GET /transactions` | Save a transaction with a timestamp and list transactions. A transaction above 10,000 raises a HIGH-severity "High Value Transaction" fraud alert and gets the status `FLAGGED`; others get `COMPLETED` unless a status was sent |
| `GET /fraud/alerts` | List fraud alerts |
| `POST /compliance/report` | Save an AML report; the plain-text request body becomes the report details |
| `GET /risk/analyze/{amount}` | Returns `{"amount", "riskLevel", "source"}`. If a script exists at `ai/predict.py`, its first line of output is the risk level (`source: python-script`); otherwise amounts above 10,000 are `HIGH` and the rest `LOW` (`source: rules`) |

Example transaction:

```json
{"customerId": 1, "amount": 15000, "transactionType": "TRANSFER"}
```

Invalid input (a missing customer id or type, an amount below 0.01, with more than two decimal places or larger than the `DECIMAL(19,2)` column, an over-long text field) returns 400 with the field errors in the RFC 9457 problem format. `GET /risk/analyze/{amount}` applies the same amount rules. An `id` sent when creating a customer or transaction is ignored, so it cannot overwrite an existing record. Compliance report text is limited to 255 characters, the size of its column.

### Current limits

- Fraud detection and the built-in risk score are one rule (an amount threshold), not a trained model.
- No Python scoring script is included; `ai/predict.py` is an optional hook. The call has a 5-second timeout and falls back to the rule when the script is missing or fails; the script's stderr is discarded, so warnings are never read as the risk level.
- `RiskProfile` and `AuditLog` entities and repositories exist, but no endpoint writes to them yet.
- No authentication.

## Run it

1. Start MySQL and create the database:

   ```sql
   CREATE DATABASE financial_risk_system;
   ```

2. Set the database credentials, which `application.properties` reads from the environment:

   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD=your_mysql_password
   ```

3. Start the API (the Maven wrapper downloads Maven if needed):

   ```bash
   ./mvnw spring-boot:run
   ```

The API runs at `http://localhost:8080`. Swagger UI is at `http://localhost:8080/swagger-ui.html`.

## Tests

```bash
./mvnw verify
```

The tests use an in-memory H2 database, so they need no MySQL server. They cover fraud flagging above the threshold, ordinary transactions, invalid, over-precise and huge amounts, ids in create requests, the risk rule, a stand-in scoring script that writes to stderr, and compliance reports.

## Project structure

```text
src/main/java/com/enterprise/risk/
  ai/           PythonRiskAnalyzer: optional hook for ai/predict.py
  config/       GlobalExceptionHandler (problem responses)
  controller/   REST endpoints
  dto/          RiskAssessment response
  entity/       JPA entities
  exception/    domain exceptions
  repository/   Spring Data repositories
  service/      fraud rule, risk score, transactions, compliance reports
```

## License

MIT. See [LICENSE](LICENSE).
