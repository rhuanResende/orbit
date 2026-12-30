# Orbit

Controle central de acesso aos sistemas da organização. Os sistemas se conectam ao Orbit e só permitem a entrada de quem estiver autorizado.

> Status: em desenvolvimento. A base de autenticação existe; a autorização por aplicação ainda não.

## Tecnologias

Java 25, Spring Boot 4, PostgreSQL, Keycloak 26, Flyway, Docker Compose e Mailpit.

## Pré-requisitos

- JDK 25
- Docker com Docker Compose

## Como executar

1. Crie o arquivo de ambiente na raiz e ajuste as senhas:

       cp .env.exemple .env

2. Suba a infraestrutura:

       docker compose up -d

3. No Keycloak (http://localhost:8081), configure (passo manual, enquanto o realm não é versionado):
   - um realm com o mesmo nome usado em `OIDC_ISSUER_URI` (no exemplo, `system`);
   - um client confidencial com o ID de `OIDC_CLIENT_ID` (no exemplo, `system-bff`);
   - a redirect URI `http://localhost:8080/login/oauth2/code/keycloak`;
   - o tema de login `orbit`.

4. Copie o segredo do client para `OIDC_CLIENT_SECRET` no `.env`.

5. Inicie a API:

       cd orbit-api
       ./mvnw spring-boot:run

## Endereços locais

| Serviço | Endereço |
|---|---|
| API | http://localhost:8080 |
| Keycloak | http://localhost:8081 |
| Mailpit | http://localhost:8025 |
| Swagger (com `OPENAPI_ENABLED=true`) | http://localhost:8080/swagger-ui.html |

## Endpoints

| Método | Caminho | Função |
|---|---|---|
| GET | `/api/auth/login` | Inicia o login |
| GET | `/api/auth/me` | Informa o usuário da sessão |
| GET | `/api/auth/csrf` | Entrega o token CSRF |
| POST | `/api/auth/logout` | Encerra a sessão da API |

## Variáveis principais

| Variável | Para que serve |
|---|---|
| `POSTGRES_*` | Banco da aplicação |
| `KEYCLOAK_DB_PASSWORD` | Banco do Keycloak |
| `KEYCLOAK_ADMIN_USERNAME` / `PASSWORD` | Administrador inicial |
| `OIDC_*` | Conexão da API com o Keycloak |
| `FRONTEND_BASE_URL` | Destino após o login (o frontend ainda não existe) |
| `SESSION_COOKIE_SECURE` | `false` apenas em desenvolvimento sem HTTPS |

Veja as decisões técnicas em [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).