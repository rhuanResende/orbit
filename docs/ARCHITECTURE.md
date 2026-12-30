# Arquitetura do Orbit

## Visão geral

    Navegador --cookie de sessão--> Orbit API --OIDC--> Keycloak --> PostgreSQL (keycloak)
                                        |
                                        +--> PostgreSQL (orbit): sessões e aplicações

## Responsabilidades

| Componente | Responsabilidade |
|---|---|
| Keycloak | Identidade: usuários, senhas e login |
| Orbit API | Sessão web e, futuramente, quem acessa qual sistema |
| PostgreSQL | Um banco para o Orbit e outro para o Keycloak |

## Fluxo de login

1. O navegador abre `/api/auth/login`.
2. A API redireciona ao Keycloak (Authorization Code com PKCE).
3. O usuário se autentica no Keycloak.
4. A API troca o código por tokens, no servidor.
5. O navegador recebe apenas o cookie de sessão.

## Decisões

| Decisão | Motivo | Custo |
|---|---|---|
| Keycloak em vez de login próprio | Não implementar senhas e protocolos de segurança | Mais um serviço para operar |
| API como BFF | Tokens não ficam expostos ao JavaScript | Exige proteção CSRF |
| Sessão no banco (Spring Session JDBC) | Sobrevive a reinícios e permite várias instâncias | Consultas extras ao banco |
| Flyway com `ddl-auto: validate` | Esquema versionado e conferido na inicialização | Toda mudança exige migration |
| Bancos separados | Isola os dados de identidade | Dois bancos para manter |

## Organização do código

Pacotes por funcionalidade (`auth`, `application`) e `configurations` para itens transversais.

## Segurança

- Cookie `HttpOnly`, `SameSite=Lax` e `Secure` por padrão.
- Sessão expira após 30 minutos de inatividade.
- Swagger desligado por padrão.
- Portas do Docker expostas apenas em `127.0.0.1`.

## Limitações atuais

- O logout não encerra a sessão no Keycloak.
- Não há papéis: basta estar autenticado.
- O realm do Keycloak não está versionado.

## Em aberto

- Como os outros sistemas vão consultar as permissões (claims no token ou chamada à API).
- Modelo de perfis e permissões por aplicação.