# Mathematical Expression API

A full-stack mathematical expression evaluation application built with **Kotlin + Ktor** and **React + Vite**.

The project combines compiler-design concepts such as **lexical analysis, syntax analysis, expression parsing, validation, and evaluation** with a REST API and interactive web frontend.

## Live Demo

**Frontend:** https://frontend-sandy-six-27dp58uic0.vercel.app/

**Backend API:** https://mathematical-expression-api.onrender.com/

> The frontend sends mathematical expressions to the Ktor backend through the `/evaluate` endpoint.

---

## Overview

The application allows users to enter mathematical expressions and receive their evaluated result through a REST API.

Instead of directly executing user-provided input, the backend processes the expression through a controlled pipeline:

```text
User Expression
      ↓
React Frontend
      ↓
POST /evaluate
      ↓
Ktor REST API
      ↓
Tokenizer / Lexer
      ↓
Parser
      ↓
Expression Representation
      ↓
Evaluator
      ↓
JSON Response
```

This separation makes the mathematical engine independent from the HTTP layer and allows the core logic to be tested separately.

---

## Features

### Backend

- Mathematical expression parsing and evaluation
- Lexical analysis through tokenization
- Syntax validation through parsing
- Operator precedence handling
- Parentheses and nested expressions
- Unary operators
- Decimal arithmetic using `BigDecimal`
- Addition, subtraction, multiplication, division, modulo, and exponentiation
- Request validation
- Structured error responses
- Request logging
- Health-check endpoint
- Automated tests
- REST API built with Ktor

### Frontend

- React-based interactive calculator
- Expression input with keyboard support
- Calculator keypad
- Calculation history
- Example expressions
- Error handling
- Loading state
- Responsive interface
- Mathematical background animation

---

## Compiler Design Concepts

The project demonstrates the following compiler-related concepts:

| Concept | Implementation |
|---|---|
| Lexical Analysis | Tokenizer / Lexer |
| Syntax Analysis | Parser |
| Expression Structure | Expression representation |
| Semantic Evaluation | Mathematical evaluator |
| Error Detection | Lexer and Parser validation |

The tokenizer converts the input string into meaningful tokens, while the parser validates the token sequence and constructs the expression structure required for evaluation.

---

## Architecture

### Frontend

The React frontend provides the user interface and sends evaluation requests to the backend.

```text
React + Vite
     ↓
User Input
     ↓
HTTP POST Request
     ↓
Ktor Backend
```

### Backend

The Ktor backend handles the HTTP request and passes the expression through the mathematical processing pipeline.

```text
HTTP Request
     ↓
Request DTO
     ↓
Tokenizer
     ↓
Parser
     ↓
Evaluator
     ↓
Response DTO
     ↓
JSON Response
```

---

## API

### Evaluate Expression

```http
POST /evaluate
```

#### Request

```json
{
  "expression": "5+3*2"
}
```

#### Response

```json
{
  "success": true,
  "expression": "5+3*2",
  "result": 11
}
```

The parser respects mathematical operator precedence, so multiplication is evaluated before addition.

For example:

```text
5 + 3 * 2
```

produces:

```text
11
```

---

## Project Structure

```text
MathExpressionAPI/
│
├── math_api_ktor/
│   ├── src/
│   ├── test/
│   ├── build.gradle.kts
│   └── ...
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   ├── vite.config.js
│   └── ...
│
└── README.md
```

### `math_api_ktor/`

Contains the Kotlin + Ktor backend, mathematical expression engine, API routes, DTOs, validation, error handling, and tests.

### `frontend/`

Contains the React + Vite web application used to interact with the API.

---

## Technology Stack

### Backend

- Kotlin
- Ktor
- Gradle
- Kotlinx Serialization
- BigDecimal

### Frontend

- React
- Vite
- JavaScript
- CSS

### Deployment

- Vercel — Frontend
- Render — Backend

### Development

- IntelliJ IDEA
- Git
- GitHub

---

## Running Locally

### Backend

Navigate to the backend directory:

```bash
cd math_api_ktor
```

Run the Ktor application:

```bash
./gradlew run
```

On Windows:

```powershell
.\gradlew.bat run
```

The backend runs locally on:

```text
http://localhost:8080
```

### Frontend

Open another terminal and navigate to:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend will be available at the local Vite development URL shown in the terminal.

---

## Example Expressions

The API supports mathematical expressions such as:

```text
5+3*2
```

```text
(10+5)*2
```

```text
25/5
```

```text
2^10
```

```text
10%3
```

```text
-5+10
```

Expressions are tokenized, parsed, validated, and evaluated by the backend.

---

## Validation and Security

User input is not treated as executable code.

Expressions are processed through the tokenizer and parser, allowing the backend to control which tokens, operators, and expression structures are accepted.

Invalid expressions are rejected with structured error responses rather than being executed directly.

This provides an additional validation layer between user input and the mathematical evaluator.

---

## Testing

The backend contains automated tests covering the mathematical engine and API behavior.

Run the test suite from the backend directory:

```powershell
.\gradlew.bat test
```

A successful build should report:

```text
BUILD SUCCESSFUL
```

---

## Deployment

The project is deployed as two separate applications:

```text
GitHub Repository
       │
       ├── math_api_ktor/
       │       ↓
       │     Render
       │
       └── frontend/
               ↓
             Vercel
```

The frontend communicates with the deployed Ktor backend through the `/evaluate` API endpoint.

---

## Contributors

- Sairaima VG
- Pavithra S


---

## Project Purpose

This project was developed to combine **Compiler Design concepts with modern web application development**.

It demonstrates how a mathematical expression can move from raw user input through lexical analysis and syntax parsing to final evaluation, while being exposed through a REST API and consumed by a modern frontend.
