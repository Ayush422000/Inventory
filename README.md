# Inventory - Spring Boot REST API

A Spring Boot 2.7.18 REST API to manage warehouse products with CRUD and stock management (increase/decrease with validation). Uses Spring Data JPA with an in-memory H2 database for easy local development and testing.

## Tech Stack
- Java 1.8
- Spring Boot 2.7.18 (Web, Data JPA, Validation)
- H2 (in-memory)
- Maven
- JUnit 5 + Spring Boot Test

## Project Structure (high-level)
- `src/main/java/com/example/inventory`
  - `model` — JPA entities (e.g., `Product`)
  - `repository` — Spring Data JPA repositories
  - `service` — Business logic (CRUD + stock rules)
  - `web` — REST controllers, DTOs, global exception handler
  - `config` — JPA auditing configuration
- `src/main/resources` — `application.yml`, `data.sql`
- `src/test/java` — unit & integration tests

## Getting Started

### 1) Prerequisites
- JDK 1.8 (ensure both `java` and `javac` are version 1.8)
- Maven installed (or use Maven Wrapper if added)

macOS (Homebrew) example:
```bash
brew install openjdk@8
sudo ln -sfn /opt/homebrew/opt/openjdk@8/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-1.8.jdk
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
export PATH="$JAVA_HOME/bin:$PATH"
java -version
javac -version
```

### 2) Configuration
No local DB setup is required. The in-memory H2 DB is configured in `src/main/resources/application.yml`.

H2 Console:
- URL: `/h2-console`
- JDBC URL: `jdbc:h2:mem:inventorydb`
- User: `sa`
- Password: (empty)

### 3) Build & Run
From the project root:
```bash
mvn clean test
mvn spring-boot:run
```
If using Maven Wrapper (optional):
```bash
./mvnw clean test
./mvnw spring-boot:run
```
The API will be available at `http://localhost:8080`.

## Running Tests
Run the full test suite (unit + integration):
```bash
mvn -DskipTests=false test
```

## API Endpoints
Base path: `/api/products`
- GET `/api/products` — list products
- GET `/api/products/{id}` — get a product by id
- POST `/api/products` — create a product
- PUT `/api/products/{id}` — update a product
- DELETE `/api/products/{id}` — delete a product
- POST `/api/products/{id}/increase` — increase stock
- POST `/api/products/{id}/decrease` — decrease stock

### Sample Requests
Create a product:
```bash
curl -i -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
        "sku": "SKU-NEW",
        "name": "New Product",
        "description": "Optional description",
        "price": 9.99,
        "stock": 3
      }'
```
Increase stock:
```bash
curl -i -X POST http://localhost:8080/api/products/1/increase \
  -H "Content-Type: application/json" \
  -d '{"amount": 5}'
```
Decrease stock (prevents going below zero):
```bash
curl -i -X POST http://localhost:8080/api/products/1/decrease \
  -H "Content-Type: application/json" \
  -d '{"amount": 2}'
```

### Validation & Error Handling
- Bean Validation on input DTOs: non-blank `sku`/`name`, non-negative `price` & `stock`.
- Stock operations require positive `amount`; decreasing below zero is rejected.
- Errors return consistent JSON with appropriate HTTP status codes (400/404).

## Seed Data
Two sample products are inserted on startup via `src/main/resources/data.sql`.

## Assumptions & Design Choices
- **SKU uniqueness**: `sku` must be unique.
- **In-memory DB**: H2 used for simplicity; data resets on each run.
- **Auditing**: `createdAt` and `updatedAt` fields managed via Spring Data JPA auditing.
- **DTOs**: Request DTOs (`ProductRequest`, `StockUpdateRequest`) used to validate inputs.
- **Service-centric rules**: `ProductService` enforces duplicate SKU checks, non-negative stock, and stock change rules.
- **Global exception handling**: `GlobalExceptionHandler` provides consistent error payloads.
- **Tests**: Unit tests for service logic; integration tests for controller endpoints and validation.

## Useful URLs
- API: `http://localhost:8080/api/products`
- H2 Console: `http://localhost:8080/h2-console`

## Notes
- If you prefer not to install Maven globally, add a Maven Wrapper (`mvn -N io.takari:maven:wrapper`) and use `./mvnw`.
- Ensure your `JAVA_HOME` points to a JDK 1.8 (not just a JRE) to compile and run tests.
- This project uses Spring Boot 2.7.18 which is the last 2.x version with long-term support and JDK 1.8 compatibility.
