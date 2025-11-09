# DressApp REST API

Sample project: a REST API built with Spring Boot designed to manage a clothing customization and retail store. It's prepared to be deployed with a Supabase-hosted database (Postgres) and is polished for showcasing in a professional portfolio.

This README is intended for recruiters and reviewers to quickly understand technical choices, try the API, and inspect the detailed endpoints provided in the repository's `ENDPOINT_*.md` files.

## Why this project stands out

- Implemented with Spring Boot (RESTful architecture) and Spring Data JPA.
- Connection prepared for Supabase (Postgres) — demonstrates experience with modern BaaS platforms.
- Automatic API documentation using OpenAPI / Swagger.
- Clean project structure: controllers, services, repositories, models, DTOs, and assemblers.
- Endpoints for users, roles, categories, products, orders (pedidos) and reviews.

## Technologies

- Java 11+ / Spring Boot
- Spring Data JPA / Hibernate
- OpenAPI (springdoc) — Swagger UI
- Supabase (Postgres) as the database provider
- Maven (wrapper included)

Note: During development Supabase (Postgres) was used (see `src/main/resources/application.properties`). If you prefer another database, change the connection properties.

## Project structure (high level)

- `src/main/java/.../controller` — REST controllers (Category, Product, Pedido, Review, Rol, User, DataFaker)
- `src/main/java/.../model` — JPA entities
- `src/main/java/.../repository` — Spring Data repositories
- `src/main/java/.../dto` — Data transfer objects
- `src/main/java/.../assembler` — Representation model assemblers
- `src/main/java/.../config` — Configuration (Swagger, DataLoader)
- `src/main/resources/application.properties` — Properties (do NOT commit credentials to GitHub)

## Endpoints and documentation

There are `ENDPOINT_*.md` files at the repository root with detailed descriptions of the available endpoints:

- `ENDPOINT_Category.md`
- `ENDPOINT_Pedido.md`
- `ENDPOINT_Review.md`
- `ENDPOINT_Usuario.md`
- `ENDPOINTS.md` (summary)

API documentation via OpenAPI/Swagger is available at:

http://localhost:8080/doc/swagger-ui.html

(If you change `server.port`, update the URL accordingly.)

## How to run (Windows PowerShell)

1) Set up environment variables for the database connection (do not include credentials in the repo). You can export them in PowerShell like this:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://<host>:5432/<db>'
$env:SPRING_DATASOURCE_USERNAME = '<username>'
$env:SPRING_DATASOURCE_PASSWORD = '<password>'
```

The project respects the standard Spring Boot properties, for example:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

2) Run with the Maven Wrapper (Windows):

```powershell
.\n+.\mvnw.cmd spring-boot:run
```

or build and run the JAR:

```powershell
.\mvnw.cmd -DskipTests package; java -jar target\*.jar
```

3) Open Swagger UI at `http://localhost:8080/doc/swagger-ui.html` to explore and test the endpoints.

## Quick examples (curl)

Get product list (example):

```powershell
curl http://localhost:8080/products
```

Create an order (example):

```powershell
curl -X POST http://localhost:8080/pedidos -H "Content-Type: application/json" -d '{ /* order body */ }'
```

See the `ENDPOINT_*.md` files for request/response payload examples.

## Quality and testing

- JPA configuration uses `spring.jpa.hibernate.ddl-auto=update` by default (useful for development). For production, change strategy and manage migrations with Flyway/Liquibase.
- Includes a basic startup test under `src/test`.

## Notes for recruiters

If you'd like an online demo or want me to deploy the service to a public environment, let me know and I can prepare it (without committing any credentials). I can walk through design decisions, trade-offs, and scaling considerations.

## Next steps / possible improvements

- Add database migrations via Flyway or Liquibase.
- Add authentication/authorization (JWT / OAuth2).
- Add integration tests and expand coverage.
- Add a CI/CD pipeline and deploy to a cloud provider with proper secret management.

#### Portfolio / learning project.
