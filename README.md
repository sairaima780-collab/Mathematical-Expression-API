# Mathematical Expression API

A backend API for evaluating mathematical expressions. The project separates the mathematical expression engine from the HTTP API so the calculation logic can be maintained and tested independently.

## Current implementation

The `math_api_ktor/` directory contains the Kotlin + Ktor implementation.

- Parses and evaluates mathematical expressions.
- Uses `BigDecimal` for decimal arithmetic.
- Supports arithmetic operators, including addition, subtraction, multiplication, division, modulo, and exponentiation.
- Exposes HTTP endpoints for expression evaluation and a health check.
- Includes request validation, structured error responses, and automated tests.

## Repository structure

```text
Mathematical-Expression-API/
├── math_api_ktor/
├── core-implementation/   # Kotlin + Ktor API and mathematical engine
└── README.md        # Project overview
```

For implementation details, setup instructions, API examples, validation rules, and test commands, see the [Ktor implementation README](math_api_ktor/README.md).

## Getting started

To run the current implementation, open the `math_api_ktor/` directory and follow the setup instructions in its [README](math_api_ktor/README.md).

## Project status

The Kotlin + Ktor backend implementation is under development. Deployment and frontend integration can be documented here as they are completed.
