# Mathematical Expression API

A Kotlin-based REST API built with [Ktor](https://ktor.io/) for parsing and evaluating mathematical expressions. The project separates the HTTP API layer from the mathematical expression engine.

## Features

- **Expression evaluation:** Supports addition (`+`), subtraction (`-`), multiplication (`*`), division (`/`), modulo (`%`), and exponentiation (`^` or `**`).
- **Expression parsing:** Uses tokenization, recursive-descent parsing, and an Abstract Syntax Tree (AST) before evaluation.
- **Decimal arithmetic:** Uses Java `BigDecimal` rather than binary floating-point `Double` for calculations.
- **Input limits:** Limits expressions to 250 characters, 15 digits per number, 10 decimal places, and 40 operator tokens. Parenthesis nesting is limited to 50 levels.
- **Power safeguards:** Supports integer exponents within the configured range and protects against excessively large power results.
- **HTTP endpoints:** Provides GET and POST evaluation endpoints and a health-check endpoint.
- **Consistent errors:** Returns structured error responses with a request ID.
- **Request tracing:** Generates an `X-Request-ID` response header and includes request information in application logs.
- **Rate limiting:** Configured for up to 30 requests per 60 seconds per remote host.
- **Request protection:** Applies a 4 KB request-body limit and validates request content and expression length.
- **API documentation:** Includes OpenAPI and Swagger UI support.

## Tech stack

- Kotlin
- Ktor 3
- Gradle (Kotlin DSL)
- kotlinx.serialization
- Java `BigDecimal`
- JUnit / Kotlin test and Ktor test host

The Gradle build is configured to use **JDK 21**.

## Project structure

The application is located in the `math_api_ktor/` directory.

```text
math_api_ktor/
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   ├── api/          # Evaluation and health routes
│   │   │   ├── dto/          # Request and response models
│   │   │   ├── engine/       # Tokenizer, parser, AST and evaluator
│   │   │   ├── service/      # Connects the API to the engine
│   │   │   ├── Http.kt       # CORS, request IDs, logging and headers
│   │   │   ├── RateLimiting.kt
│   │   │   ├── Routing.kt
│   │   │   ├── Serialization.kt
│   │   │   ├── StatusPages.kt
│   │   │   └── main.kt
│   │   └── resources/
│   │       ├── application.yaml
│   │       ├── documentation.yaml
│   │       └── logback.xml
│   └── test/
│       └── kotlin/           # API integration and engine tests
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

## Getting started

### Prerequisites

- JDK 21
- Git (to clone the repository)

### Run locally

1. Clone the repository:

   ```bash
   git clone https://github.com/sairaima780-collab/Mathematical-Expression-API.git
   ```

2. Open the project directory:

   ```bash
   cd Mathematical-Expression-API/math_api_ktor
   ```

3. Run the application using the Gradle wrapper.

   **Windows PowerShell:**

   ```powershell
   .\gradlew.bat run
   ```

   **macOS / Linux:**

   ```bash
   ./gradlew run
   ```

The server listens on port **8080** by default.

## API endpoints

### Health check

`GET /health`

Checks whether the application is running.

Example:

```bash
curl http://localhost:8080/health
```

Example response:

```json
{
  "status": "UP",
  "application": "Mathematical Expression API Application"
}
```

### Evaluate an expression — POST

`POST /evaluate`

Send the expression as JSON. Set the request content type to `application/json`.

Example:

```bash
curl -X POST http://localhost:8080/evaluate \
  -H "Content-Type: application/json" \
  -d "{\"expression\": \"2 + 3 * 4\"}"
```

Example response:

```json
{
  "success": true,
  "expression": "2 + 3 * 4",
  "result": 14
}
```

### Evaluate an expression — GET

`GET /evaluate?expression=<expression>`

Example:

```text
http://localhost:8080/evaluate?expression=2%2B3*4
```

The expression must be supplied exactly once as the `expression` query parameter.

## Supported operators and rules

| Operator | Meaning |
|---|---|
| `+` | Addition |
| `-` | Subtraction / unary negative |
| `*` | Multiplication |
| `/` | Division |
| `%` | Modulo |
| `^` or `**` | Exponentiation |
| `( )` | Grouping |

Additional rules:

- Decimal values such as `.5` are accepted.
- A number may contain at most 15 digits and 10 decimal places.
- An expression may contain at most 250 characters and 40 operator tokens.
- Parenthesis nesting is limited to 50 levels.
- Exponents must be integers and must stay within the evaluator's configured limit.
- Division and modulo by zero are rejected.
- Division results are rounded to 9 decimal places using `HALF_UP`.

## Error responses

Errors use a consistent JSON structure. The `requestId` can be matched with the `X-Request-ID` response header and application logs.

Example:

```json
{
  "success": false,
  "message": "Division by zero",
  "requestId": "<generated-request-id>"
}
```

Common HTTP statuses include:

| Status | Meaning |
|---|---|
| `400` | Invalid expression or request |
| `403` | Request origin is not allowed |
| `404` | Endpoint not found |
| `405` | HTTP method not allowed |
| `413` | Request body exceeds the configured limit |
| `415` | Unsupported content type |
| `429` | Rate limit exceeded |
| `500` | Unexpected server error |

## Run tests

From the `math_api_ktor/` directory:

**Windows PowerShell:**

```powershell
.\gradlew.bat test
```

**macOS / Linux:**

```bash
./gradlew test
```

To build the project:

```bash
./gradlew build
```

On Windows, use `.gradlew.bat build`.

## Local frontend CORS configuration

The current CORS configuration allows these local development origins:

- `http://localhost:5500`
- `http://127.0.0.1:5500`

When deploying the API or connecting a frontend hosted elsewhere, update the allowed origins in `Http.kt` to include the intended frontend origin. Do not use a permissive wildcard origin for a production deployment.

## License

No license has been specified yet.
