# DressApp REST API

Proyecto de ejemplo: una API REST desarrollada con Spring Boot pensada para gestionar una tienda de personalización y venta de ropa. Está preparada para desplegarse con una base de datos alojada en Supabase (Postgres) y está lista para ser mostrada en un portafolio profesional.

Esta README está pensada para que reclutadores y evaluadores puedan entender rápidamente las decisiones técnicas, probar la API y revisar los endpoints detallados incluidos en los archivos `ENDPOINT_*.md` del repositorio.

## ¿Por qué este proyecto destaca?

- Implementado con Spring Boot (arquitectura RESTful) y Spring Data JPA.
- Conexión preparada para Supabase (Postgres) — ideal para mostrar experiencia con BaaS moderno.
- Documentación automática de la API con OpenAPI / Swagger.
- Estructura limpia: controllers, services, repositories, models, DTOs y assemblers.
- Endpoints para usuarios, roles, categorías, productos, pedidos y reseñas.

## Tecnologías

- Java 11+ / Spring Boot
- Spring Data JPA / Hibernate
- OpenAPI (springdoc) — Swagger UI
- Supabase (Postgres) como proveedor de la base de datos
- Maven (wrapper incluido)

> Nota: durante el desarrollo se utilizó Supabase con un clúster PostgreSQL (revisa `src/main/resources/application.properties`). Si prefieres usar otra base de datos, cambia las propiedades de conexión.

## Estructura principal

- `src/main/java/.../controller` — Controladores REST (Category, Product, Pedido, Review, Rol, User, DataFaker)
- `src/main/java/.../model` — Entidades JPA
- `src/main/java/.../repository` — Repositorios Spring Data
- `src/main/java/.../dto` — Objetos de transferencia
- `src/main/java/.../assembler` — Convertidores a modelos de representación
- `src/main/java/.../config` — Configuración (Swagger, DataLoader)
- `src/main/resources/application.properties` — Propiedades (no subas credenciales a GitHub)

## Endpoints y documentación

Hay archivos `ENDPOINT_*.md` en la raíz del proyecto que describen en detalle los endpoints disponibles:

- `ENDPOINT_Category.md`
- `ENDPOINT_Pedido.md`
- `ENDPOINT_Review.md`
- `ENDPOINT_Usuario.md`
- `ENDPOINTS.md` (resumen)

Además, la API expone documentación OpenAPI/Swagger en:

http://localhost:8080/doc/swagger-ui.html

(Si cambias `server.port`, reemplaza el puerto en la URL.)

## Cómo ejecutar (Windows PowerShell)

1) Configura las variables de entorno para la conexión a la base de datos (no incluyas credenciales en el repositorio). Puedes exportarlas en PowerShell así:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://<host>:5432/<db>'
$env:SPRING_DATASOURCE_USERNAME = '<usuario>'
$env:SPRING_DATASOURCE_PASSWORD = '<contraseña>'
```

El proyecto también respeta las propiedades estándar de Spring Boot, por ejemplo:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

2) Ejecutar con Maven Wrapper (Windows):

```powershell
.\mvnw.cmd spring-boot:run
```

o construir y ejecutar el JAR:

```powershell
.\mvnw.cmd -DskipTests package; java -jar target\*.jar
```

3) Accede a Swagger UI en `http://localhost:8080/doc/swagger-ui.html` para explorar y probar los endpoints.

## Ejemplos rápidos (curl)

Obtener lista de productos (ejemplo):

```powershell
curl http://localhost:8080/products
```

Crear un pedido (ejemplo):

```powershell
curl -X POST http://localhost:8080/pedidos -H "Content-Type: application/json" -d '{ /* cuerpo del pedido */ }'
```

Consulta los archivos `ENDPOINT_*.md` para ver payloads y respuestas esperadas.

## Calidad y pruebas

- Configuración de JPA: `spring.jpa.hibernate.ddl-auto=update` por defecto (útil para desarrollo). Para producción, cambia la estrategia y administra migraciones con Flyway/Liquibase.
- Incluye pruebas de arranque en `src/test`.

## Notas para reclutadores

Si te interesa ver una demo en línea o quieres que despliegue el servicio en un entorno público, escríbeme y lo preparo (sin credenciales en el repo). Puedo explicar decisiones de diseño, trade-offs y cómo escalar la aplicación.

## Próximos pasos / mejoras posibles

- Añadir migraciones con Flyway o Liquibase.
- Autenticación y autorización (JWT / OAuth2).
- Tests de integración y cobertura más amplia.
- Pipeline CI/CD y despliegue en cloud (Heroku/Vercel/Azure/GCP) con secretos gestionados.

#### Proyecto de aprendizaje / portafolio.

