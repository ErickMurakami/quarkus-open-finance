# Quarkus Open Finance

[English](README.md) | **Português (Brasil)**

Uma API para hospedar por conta própria, feita para reunir as contas bancárias e transações de uma família em um só lugar por meio do Open Finance.

O objetivo é acompanhar saldos, gastos, parcelas e despesas recorrentes sem digitar transações à mão: os dados devem vir de provedores de Open Finance, não de lançamentos manuais.

> [!NOTE]
> **Estágio inicial.** Hoje o projeto tem login com Google, criação do grupo familiar e o modelo do banco de dados. Ele ainda não se conecta a nenhum banco. Estou desenvolvendo para a minha própria casa e como projeto de portfólio e estudo. Fique à vontade para rodar a sua própria instância, mas não há versão hospedada nem promessa de suporte.

No código e na API, o grupo familiar se chama `household`.

## Status

### Implementado

- Login com Google (OpenID Connect), com exigência de e-mail verificado
- O primeiro login cria o grupo familiar e define o usuário como `OWNER`
- Os logins seguintes retornam o usuário e seu grupo; contas Google desconhecidas recebem `403`
- Esquema do banco, entidades JPA e repositórios para grupos familiares, contas, saldos, transações e parcelamentos
- Endpoints públicos de health check e Swagger UI em desenvolvimento

As partes de contas bancárias e transações são, por enquanto, apenas um modelo de dados: nenhum endpoint ou serviço as utiliza.

### Planejado

1. Estabilizar o login e ampliar os testes
2. Convites para o grupo familiar e aplicação das permissões por papel
3. Interface para provedores de Open Finance, com um adaptador mock/sandbox
4. Sincronização de contas e transações
5. Resumos e categorias
6. Assistente de IA que responde perguntas usando os dados reais da família, como gastos por categoria, próximas parcelas e despesas fora do comum
7. Frontend, quando a API estiver estável

O Brasil vem primeiro. A [Pluggy](https://pluggy.ai) é a principal candidata a provedor, que ficará atrás de uma interface para poder ser substituído ou simulado. O LangChain4j já está no `pom.xml` como preparação para o assistente, mas nenhum código o utiliza.

## Tecnologias

Java 25, Quarkus 4, PostgreSQL 18, Hibernate ORM com Panache, Flyway, Quarkus OIDC, SmallRye OpenAPI e Health.

## Como começar

Você precisa do JDK 25, do Docker com Compose e de uma conta Google para criar o cliente OAuth. O Maven Wrapper já está incluído.

**1. Crie um cliente OAuth no Google**

No [Google Cloud Console](https://console.cloud.google.com/apis/credentials), crie um cliente OAuth do tipo *Aplicativo da Web* com este URI de redirecionamento autorizado:

```text
http://localhost:8000/q/oidc/callback
```

**2. Configure o ambiente**

```bash
cp .env.example .env
```

| Variável | Finalidade | Padrão em desenvolvimento |
| --- | --- | --- |
| `GOOGLE_CLIENT_ID` | ID do cliente OAuth do Google | nenhum, obrigatória |
| `GOOGLE_CLIENT_SECRET` | Segredo do cliente OAuth do Google | nenhum, obrigatória |
| `DB_USERNAME` | Usuário do banco | `open_finance` |
| `DB_PASSWORD` | Senha do banco | `development` |
| `DB_URL` | URL JDBC | `jdbc:postgresql://localhost:5432/open_finance` |

**3. Inicie o banco e a aplicação**

```bash
docker compose up -d postgres
./mvnw quarkus:dev
```

A API fica disponível em `http://localhost:8000`. O Flyway aplica as migrações na inicialização.

## Primeiro login

1. Abra `http://localhost:8000/q/swagger-ui` no navegador. Você será redirecionado ao Google para entrar.
2. Depois de entrar, abra novamente o endereço do Swagger UI se não voltar para ele automaticamente.
3. Chame `POST /auth/login` com os dados do grupo familiar:

```json
{
  "name": "Minha casa",
  "currencyCode": "BRL",
  "timezone": "America/Sao_Paulo"
}
```

`currencyCode` deve ser um código ISO 4217 e `timezone`, um fuso horário válido. A resposta contém `user`, `household` e `firstLogin`. O corpo só é necessário no primeiro login.

A autenticação usa um cookie de sessão do navegador, então uma chamada `curl` sem sessão é redirecionada ao Google.

## Endpoints

| Caminho | Acesso | Descrição |
| --- | --- | --- |
| `POST /auth/login` | Autenticado | Cria o grupo familiar no primeiro login e retorna o usuário e o grupo |
| `GET /openapi` | Autenticado | Documento OpenAPI |
| `GET /q/swagger-ui` | Autenticado | Swagger UI, apenas em desenvolvimento |
| `GET /q/health` | Público | Health checks |

## Grupo familiar e papéis

Cada instalação tem um único grupo familiar, por decisão de projeto. Enquanto não houver convites, só o primeiro usuário consegue usar a aplicação.

Os papéis `OWNER`, `ADMIN` e `MEMBER` existem no modelo de dados, mas **nenhuma permissão é aplicada ainda**. O comportamento pretendido é:

| Papel | Permissões planejadas |
| --- | --- |
| `OWNER` | Gerencia o grupo familiar, os membros e as contas conectadas |
| `ADMIN` | Convida membros e gerencia conexões e categorias; não pode remover o dono nem excluir o grupo |
| `MEMBER` | Consulta as finanças da família e usa o assistente; não pode gerenciar membros nem conexões |

## Modelo de dados

```mermaid
erDiagram
    APP_USERS ||--o{ HOUSEHOLD_MEMBERS : "participa como"
    HOUSEHOLDS ||--o{ HOUSEHOLD_MEMBERS : tem
    HOUSEHOLD_MEMBERS ||--o{ FINANCIAL_ACCOUNTS : possui
    FINANCIAL_INSTITUTIONS ||--o{ FINANCIAL_ACCOUNTS : oferece
    FINANCIAL_ACCOUNTS ||--o{ ACCOUNT_BALANCES : registra
    FINANCIAL_ACCOUNTS ||--o{ FINANCIAL_TRANSACTIONS : "contém"
    HOUSEHOLDS ||--o{ INSTALLMENT_PLANS : tem
    INSTALLMENT_PLANS |o--o{ FINANCIAL_TRANSACTIONS : agrupa
```

Os dados da conexão com o provedor, como a validade do consentimento e a última sincronização, ficam na própria conta financeira. O esquema completo está em [`V1__create_entities.sql`](src/main/resources/db/migration/V1__create_entities.sql).

O código é organizado por domínio em `src/main/java/dev/erickmurakami/openfinance`: `identity`, `household`, `banking`, `transaction` e `common`.

## Testes

Os testes precisam de um PostgreSQL em execução e usam as variáveis `DB_*` acima. Por padrão, portanto, eles se conectam ao banco de desenvolvimento.

```bash
docker compose up -d postgres
./mvnw verify
```

Hoje existe um único teste, que verifica se a aplicação inicia e se as migrações são executadas. O GitHub Actions roda o mesmo goal do Maven em pushes e pull requests para a `main`.

## Executando a aplicação empacotada

As variáveis `DB_*` valem apenas para os perfis de desenvolvimento e teste. Na aplicação empacotada, defina as variáveis de datasource do Quarkus, além de `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET`:

```bash
./mvnw package

export QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://localhost:5432/open_finance
export QUARKUS_DATASOURCE_USERNAME=open_finance
export QUARKUS_DATASOURCE_PASSWORD=sua-senha
java -jar target/quarkus-app/quarkus-run.jar
```

O `./mvnw package` também executa os testes, então o PostgreSQL precisa estar rodando.

## Limitações conhecidas

- Primeiros logins simultâneos não estão protegidos entre si e podem criar mais de um grupo familiar. Já existe no código um bloqueio no banco para isso, mas ele ainda não é chamado.
- As regras de login e de grupo familiar não têm testes automatizados.

## Licença

[MIT](LICENSE) © 2026 Erick Hideki Murakami
