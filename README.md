# Quarkus Open Finance

A household finance aggregator skeleton built with Java 25, Quarkus,
PostgreSQL and Hibernate ORM with Panache.

The project currently provides the initial domain model and Google OIDC
authentication with household bootstrap.

Open Finance provider integration is planned but is not implemented yet.

## Requirements

- JDK 25
- Maven (or the included Maven Wrapper)
- Docker Compose
- A Google OAuth 2.0 / OpenID Connect client

## Database

Start PostgreSQL:

```bash
docker compose up -d postgres
