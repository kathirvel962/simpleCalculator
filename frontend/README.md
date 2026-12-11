# Scientific Calculator (React + Spring Boot)

A modern, responsive, full-stack **Scientific Calculator** built with **React.js (Vite)** on the frontend and **Java Spring Boot** on the backend.

## Features

### Basic Operations
- Addition (`+`), Subtraction (`-`), Multiplication (`×`), Division (`÷`), Percentage (`%`)
- Decimal calculations
- Clear (`AC`), Delete last token (`DEL`), Positive/Negative toggle (`+/-`)

### Scientific Operations
- Trigonometry: `sin`, `cos`, `tan`, `sin⁻¹`, `cos⁻¹`, `tan⁻¹` with **DEG** and **RAD** mode toggle
- Logarithms: `log` (base 10), `ln` (natural log)
- Powers & Roots: `√` (square root), `∛` (cube root), `x²`, `x³`, `xʸ`, `eˣ`, `1/x`
- Factorial (`n!`), Parentheses (`(`, `)`), Constants (`π`, `e`)

### Additional Capabilities
- In-memory calculation history with one-click reuse and clear history
- Full keyboard support (`0-9`, `+ - * / ^ % ! ( )`, `Enter` / `=` to calculate, `Backspace` to delete, `Esc` / `Delete` to clear, plus typing function names like `sin(30)`)
- Safe recursive-descent expression parser on the backend (no `eval()` or unsafe scripting engines)
- Graceful error handling for division by zero, domain errors (e.g., negative factorial, `sqrt(-1)`, `tan(90°)`), and invalid syntax
- Real-time backend API health indicator

---

## Project Structure

```text
simpleCalculator/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/calculator/
│       │   │   ├── CalculatorApplication.java
│       │   │   ├── controller/CalculatorController.java
│       │   │   ├── dto/
│       │   │   │   ├── CalculateRequest.java
│       │   │   │   ├── CalculateResponse.java
│       │   │   │   ├── ErrorResponse.java
│       │   │   │   ├── HealthResponse.java
│       │   │   │   └── HistoryEntry.java
│       │   │   ├── exception/
│       │   │   │   ├── DivisionByZeroException.java
│       │   │   │   ├── GlobalExceptionHandler.java
│       │   │   │   ├── InvalidExpressionException.java
│       │   │   │   └── MathDomainException.java
│       │   │   └── service/
│       │   │       ├── AngleMode.java
│       │   │       ├── CalculatorService.java
│       │   │       └── ExpressionEvaluator.java
│       │   └── resources/application.properties
│       └── test/java/com/calculator/
│           ├── controller/CalculatorControllerTest.java
│           └── service/ExpressionEvaluatorTest.java
├── frontend/
│   ├── .env
│   ├── .env.example
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── App.jsx
│       ├── main.jsx
│       ├── components/
│       │   ├── BasicPad.jsx
│       │   ├── Display.jsx
│       │   ├── Header.jsx
│       │   ├── HistoryPanel.jsx
│       │   └── ScientificPad.jsx
│       ├── services/calculatorApi.js
│       └── styles/calculator.css
└── README.md
```

---

## Prerequisites

- **Java 17 or later** (`java -version`)
- **Apache Maven 3.8+** (`mvn -version`)
- **Node.js 18+** and **npm** (`node -v`, `npm -v`)

---

## Running Locally

The backend and frontend are completely independent and can be started in separate terminals.

### 1. Start the Spring Boot Backend

```bash
cd backend
mvn spring-boot:run
```

The backend runs on `http://localhost:8080`.

### 2. Start the React Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend runs on `http://localhost:5173` and communicates with `VITE_API_BASE_URL` (default `http://localhost:8080` in `frontend/.env`).

---

## Running Tests & Builds

### Backend Unit & API Integration Tests

```bash
cd backend
mvn test
```

### Frontend Production Build

```bash
cd frontend
npm run build
```

---

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/calculator/calculate` | Evaluates `{ "expression": "sin(30) + 5", "angleMode": "DEG" }` |
| `GET` | `/api/calculator/history` | Returns the list of in-memory calculation history entries |
| `DELETE` | `/api/calculator/history` | Clears all stored calculation history |
| `GET` | `/api/calculator/health` | Returns backend service health and history count |

---

## AWS EC2 / Custom VPC Deployment Guide

Both tiers are configured via environment variables for deployment on AWS EC2 inside a custom VPC:

1. **Backend (Private or Public EC2 Subnet)**:
   - Build JAR:
     ```bash
     cd backend
     mvn clean package -DskipTests
     ```
   - Run with environment variables:
     ```bash
     SERVER_ADDRESS=0.0.0.0 \
     SERVER_PORT=8080 \
     CORS_ALLOWED_ORIGINS="http://<FRONTEND_EC2_OR_ALB_ORIGIN>" \
     java -jar target/scientific-calculator-backend-1.0.0.jar
     ```
2. **Frontend (EC2 / Nginx or ALB)**:
   - Set `VITE_API_BASE_URL` before building (e.g., to the backend ALB/EC2 URL or `/` if proxied by Nginx):
     ```bash
     cd frontend
     VITE_API_BASE_URL=http://<BACKEND_PUBLIC_OR_INTERNAL_HOST>:8080 npm run build
     ```
   - Serve `frontend/dist/` with Nginx (and optionally proxy `/api/` to the backend instance on port `8080`).
3. **VPC Security Groups**:
   - Allow inbound `80`/`443` to the frontend/ALB.
   - Allow inbound `8080` to the backend EC2 instance only from the frontend/ALB security group (or Nginx reverse proxy).
