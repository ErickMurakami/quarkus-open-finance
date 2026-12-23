# Quarkus Open Finance

**English** | [Português (Brasil)](README.pt-BR.md)

A self-hosted API meant to bring a household's bank accounts and transactions together in one place through Open Finance.

The goal is to see balances, spending, installments and recurring expenses without typing transactions in by hand: data should come from Open Finance providers, not manual entry.

> [!NOTE]
> **Early stage.** Today the project has Google login, household creation and the database model. It does not connect to any bank yet. I am building it for my own household and as a portfolio and study project. You are welcome to run it yourself, but there is no hosted version and no promise of support.

## Status

### Implemented

- Google sign-in (OpenID Connect), requiring a verified email
- First login creates the household and makes that user its `OWNER`
- Later logins return the user and their household; unknown Google accounts receive `403`
- Database schema, JPA entities and repositories for households, accounts, balances, transactions and installment plans
- Public health endpoints, and Swagger UI in development

The banking and transaction parts are only a data model so far: no endpoint or service uses them.

### Planned

1. Stabilise login and expand the tests
2. Household invitations and role enforcement
3. Open Finance provider interface with a mock/sandbox adapter
4. Account and transaction synchronisation
5. Summaries and categories
6. AI assistant that answers questions using the household's real data, such as spending by category, upcoming installments and unusual expenses
7. Frontend, once the API is stable

Brazil comes first. [Pluggy](https://pluggy.ai) is the leading candidate for the provider, which will sit behind an interface so it can be replaced or mocked. LangChain4j is already in `pom.xml` as a placeholder for the assistant, but no code uses it.

## Stack

Java 25, Quarkus 4, PostgreSQL 18, Hibernate ORM with Panache, Flyway, Quarkus OIDC, SmallRye OpenAPI and Health.

## Getting started

You need JDK 25, Docker with Compose, and a Google account to create the OAuth client. The Maven Wrapper is included.

**1. Create a Google OAuth client**

In the [Google Cloud Console](https://console.cloud.google.com/apis/credentials), create an OAuth client of type *Web application* with this authorised redirect URI:

```text
http://localhost:8000/q/oidc/callback
```

**2. Configure the environment**

```bash
cp .env.example .env
```

| Variable | Purpose | Development default |
| --- | --- | --- |
| `GOOGLE_CLIENT_ID` | Google OAuth client ID | none, required |
| `GOOGLE_CLIENT_SECRET` | Google OAuth client secret | none, required |
| `DB_USERNAME` | Database user | `open_finance` |
| `DB_PASSWORD` | Database password | `development` |
| `DB_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/open_finance` |

**3. Start the database and the application**

```bash
docker compose up -d postgres
./mvnw quarkus:dev
```

The API listens on `http://localhost:8000`. Flyway applies the migrations at startup.

## First login

1. Open `http://localhost:8000/q/swagger-ui` in a browser. You are redirected to Google to sign in.
2. After signing in, open the Swagger UI address again if you are not taken back to it.
3. Call `POST /auth/login` with the household details:

```json
{
  "name": "My household",
  "currencyCode": "BRL",
  "timezone": "America/Sao_Paulo"
}
```

`currencyCode` must be an ISO 4217 code and `timezone` a valid zone ID. The response contains `user`, `household` and `firstLogin`. The body is only needed for the first login.

Authentication uses a browser session cookie, so a plain `curl` call without a session is redirected to Google.

## Endpoints

| Path | Access | Description |
| --- | --- | --- |
| `POST /auth/login` | Signed in | Creates the household on first login, then returns the user and household |
| `GET /openapi` | Signed in | OpenAPI document |
| `GET /q/swagger-ui` | Signed in | Swagger UI, development only |
| `GET /q/health` | Public | Health checks |

## Households and roles

Each installation holds one household, by design. Until invitations exist, only its first user can use the application.

The `OWNER`, `ADMIN` and `MEMBER` roles exist in the data model, but **no permissions are enforced yet**. The intended behaviour is:

| Role | Planned permissions |
| --- | --- |
| `OWNER` | Manages the household, its members and connected accounts |
| `ADMIN` | Invites members and manages connections and categories; cannot remove the owner or delete the household |
| `MEMBER` | Views household finances and uses the assistant; cannot manage members or connections |

## Data model

```mermaid
erDiagram
    APP_USERS ||--o{ HOUSEHOLD_MEMBERS : "joins as"
    HOUSEHOLDS ||--o{ HOUSEHOLD_MEMBERS : has
    HOUSEHOLD_MEMBERS ||--o{ FINANCIAL_ACCOUNTS : owns
    FINANCIAL_INSTITUTIONS ||--o{ FINANCIAL_ACCOUNTS : provides
    FINANCIAL_ACCOUNTS ||--o{ ACCOUNT_BALANCES : records
    FINANCIAL_ACCOUNTS ||--o{ FINANCIAL_TRANSACTIONS : contains
    HOUSEHOLDS ||--o{ INSTALLMENT_PLANS : has
    INSTALLMENT_PLANS |o--o{ FINANCIAL_TRANSACTIONS : groups
```

Provider connection details, such as consent expiry and last sync, are stored on the financial account. The full schema is in [`V1__create_entities.sql`](src/main/resources/db/migration/V1__create_entities.sql).

The code is organised by domain under `src/main/java/dev/erickmurakami/openfinance`: `identity`, `household`, `banking`, `transaction` and `common`.

## Tests

The tests need a running PostgreSQL and use the `DB_*` settings above, so by default they connect to the development database.

```bash
docker compose up -d postgres
./mvnw verify
```

There is currently one test, which checks that the application starts and the migrations run. GitHub Actions runs the same Maven goal on pushes and pull requests to `main`.

## Running the packaged application

The `DB_*` variables only apply to the development and test profiles. For the packaged application, set the Quarkus datasource variables, along with `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`:

```bash
./mvnw package

export QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://localhost:5432/open_finance
export QUARKUS_DATASOURCE_USERNAME=open_finance
export QUARKUS_DATASOURCE_PASSWORD=your-password
java -jar target/quarkus-app/quarkus-run.jar
```

`./mvnw package` also runs the tests, so PostgreSQL must be running.

## Known limitations

- Simultaneous first logins are not protected against each other and could create more than one household. A database lock for this exists in the code but is not called yet.
- The login and household rules have no automated tests.

## License

[MIT](LICENSE) © 2026 Erick Hideki Murakami
