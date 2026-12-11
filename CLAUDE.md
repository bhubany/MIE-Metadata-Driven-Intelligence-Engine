# CLAUDE.md

Guidance for AI coding agents (Claude Code and similar) working in this repository.

## Project

Backend for a real-time AI chat system: clients send a message, the server calls an LLM and
**streams** the response back token by token. Early stage: a multi-module Maven skeleton with
`ChatApplication` and the LLM client contract (`intelligence`), no endpoints yet.

- Java 25, Spring Boot 4.2 (Spring Framework 7), Maven via the wrapper (`./mvnw`)
- Starters: Web MVC (servlet), Spring Security, Spring Data JPA, Lombok
- Base package: `com.ai.agent.chat`
- Multi-module Maven build: `intelligence`, `core`, `server` (see Modules below)
- Config: `server/src/main/resources/application.yaml`

## Commands

Run from the repo root (the reactor builds modules in dependency order).

```bash
./mvnw compile                             # compile all modules
./mvnw test                                # all tests
./mvnw test -pl core -am                   # one module (plus what it depends on)
./mvnw test -pl server -am -Dtest=ClassName -Dsurefire.failIfNoSpecifiedTests=false
./mvnw spring-boot:run -pl server -am      # run locally (port 8080)
./mvnw package                             # executable jar: server/target/chat-<version>.jar
```

Always run `./mvnw test` before saying a change is done, and report failures with their output.

## Known issue

`ChatApplicationTests.contextLoads` fails: JPA is on the classpath but no JDBC driver or
`spring.datasource.*` is configured. Fix by adding a driver (e.g. PostgreSQL for runtime, H2 or
Testcontainers for tests) and datasource config. Ask before choosing the database.

## Modules

Dependencies go one way only: **`server` → `core` → `intelligence`**. Never add a reverse or
skipping dependency (e.g. `intelligence` → `core`).

| Module         | Role                                     | Base package                  | Main deps            |
|----------------|------------------------------------------|-------------------------------|----------------------|
| `intelligence` | Generic AI platform (LLM clients, later more AI features) | `com.ai.agent.intelligence` | spring-boot-autoconfigure |
| `core`         | Business logic, domain, persistence      | `com.ai.agent.chat.core`      | intelligence, Data JPA |
| `server`       | Runnable app: HTTP, SSE, security        | `com.ai.agent.chat` / `.server` | core, Web MVC, Security |

### `intelligence`: keep it portable

It must be liftable into another project unchanged:

- No imports from `com.ai.agent.chat..`, no chat-specific names or concepts.
- No web, JPA or security dependencies.
- Beans are registered through `IntelligenceAutoConfiguration` (listed in
  `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`), not
  component scanning. Guard provider beans with `@ConditionalOnMissingBean` / property conditions.
- Config lives under the `intelligence.*` prefix (`IntelligenceProperties`).
- Public API: `llm.LlmClient` (`stream(request, listener)` returns a cancellable `LlmStream`),
  `LlmRequest`, `LlmMessage`, `LlmStreamListener`. Add providers as new sub-packages
  (e.g. `llm.openai`, `llm.anthropic`).
- Test with `ApplicationContextRunner`, not `@SpringBootTest`.

### Package layout

```
core/    com.ai.agent.chat.core.chat          chat use cases (calls LlmClient, saves replies)
         com.ai.agent.chat.core.conversation  JPA entities + repositories
server/  com.ai.agent.chat                    ChatApplication (scans com.ai.agent.chat.**)
         com.ai.agent.chat.server.chat        controllers, request/response records, SSE
         com.ai.agent.chat.server.security    SecurityFilterChain, auth config
         com.ai.agent.chat.server.config      web-layer @Configuration (streaming executor)
         com.ai.agent.chat.server.common      @RestControllerAdvice, API exceptions
```

`ChatApplication` sits in `com.ai.agent.chat`, so component, entity and repository scanning
covers `core` automatically. `intelligence` is wired only through auto-configuration.

## Architecture conventions

- **Streaming**: this is a servlet (MVC) app, not WebFlux. Stream with `SseEmitter`
  (`text/event-stream`) or `ResponseBodyEmitter`. Don't block servlet threads while waiting
  for the LLM: run the upstream call on a separate executor (virtual threads are fine on Java 25,
  `spring.threads.virtual.enabled=true`). Always handle client disconnects (`onCompletion`,
  `onTimeout`, `onError`) and cancel the upstream LLM request.
- Do not add `spring-boot-starter-webflux` without asking, because mixing the two stacks changes
  how the app runs.
- Keep the LLM provider behind `LlmClient` (in `intelligence`) so it can be swapped or mocked in tests.
- Controllers (`server`) stay thin and logic lives in services (`core`). Use records for DTOs and never expose JPA
  entities from controllers.
- Typed config uses `@ConfigurationProperties` records, not scattered `@Value`.
- Use constructor injection (`@RequiredArgsConstructor` or an explicit constructor), not field
  `@Autowired`.
- Spring Security is on and locks every endpoint by default. Any new public endpoint needs an
  explicit rule in the `SecurityFilterChain`.

## Code style

- Java files use tabs (Spring Initializr style). See `.editorconfig`.
- Lombok is allowed for entities and boilerplate. Prefer records for immutable data.
- Tests: JUnit 5 + AssertJ. Use slice tests (`@WebMvcTest`, `@DataJpaTest`) over
  `@SpringBootTest` where possible. Mock the LLM client in tests and never call a real provider.

## Secrets

- Never hardcode API keys or credentials. Read them from env vars (see `.env.example`).
- Never commit `.env`, `application-local.*`, or `.claude/settings.local.json`.
- Don't read `.env` (blocked in `.claude/settings.json`).

## Git

- Small, focused commits with imperative messages (`Add SSE chat endpoint`).
- Don't commit or push unless asked.
