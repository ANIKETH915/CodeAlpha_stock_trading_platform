# Database foundation

The Spring Boot backend uses PostgreSQL, Spring Data JPA and Flyway. Hibernate validates the schema instead of creating or updating it. The desktop simulator and its existing data remain separate. No personal portfolio data is imported.

## Configure a dedicated PostgreSQL database

Create an empty TradeFlow database and an application database role with permission to manage the schema in that database. Do not use a shared production database. For Neon, use a dedicated development branch and the JDBC connection string with TLS (for example `jdbc:postgresql://HOST/DB?sslmode=require`). Supply these environment variables in a local terminal or hosting secrets manager, never in Git:

- `TRADEFLOW_DB_URL`: JDBC PostgreSQL URL
- `TRADEFLOW_DB_USER`: database role
- `TRADEFLOW_DB_PASSWORD`: password for that role

After configuring them, run `mvn -pl backend spring-boot:run` from the repository root. Flyway applies two migrations, creating a stock quote table and five fictional INR starting prices. Check `GET /actuator/health`, `GET /api/v1/status`, `GET /api/v1/market/stocks`, and `GET /api/v1/market/stocks/AAPL`. An unknown symbol returns HTTP 404. Quotes are static simulated starting values until a market simulation or provider is implemented; `updatedAt` records the seed insertion time, not a real exchange quote timestamp.

## Testing

Run `mvn clean verify` from the root. The test profile uses an isolated H2 in-memory database with PostgreSQL compatibility mode, not a real PostgreSQL server. A dedicated PostgreSQL smoke test is still required before deployment. H2 is test-scope only. The default runtime requires PostgreSQL credentials; it never silently falls back to H2.

## Scope

This phase creates only the read-only market foundation. Authentication, user accounts, orders, portfolio transactions and live prices are intentionally deferred. No new write endpoints are exposed. The API is not a production-ready trading platform.
