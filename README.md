# AI Chat Backend

A Spring Boot backend for real-time AI chat. Clients send messages and the server streams the
LLM's reply back as it is generated, using Server-Sent Events.

> **Status:** early scaffold. The streaming endpoints, persistence and LLM integration are not
> built yet.

## Tech stack

| Area        | Choice                                   |
|-------------|------------------------------------------|
| Language    | Java 25                                  |
| Framework   | Spring Boot 4.2 (Web MVC, servlet stack) |
| Security    | Spring Security                          |
| Persistence | Spring Data JPA (database TBD)           |
| Build       | Maven (wrapper included)                 |
| Utilities   | Lombok                                   |

## Prerequisites

- JDK 25 (`java -version`)
- No Maven install needed, because `./mvnw` downloads it

## Getting started

```bash
cp .env.example .env        # then fill in values
./mvnw spring-boot:run -pl server -am   # starts on http://localhost:8080
```

### Common commands

```bash
./mvnw compile                 # compile all modules
./mvnw test                    # run all tests
./mvnw test -pl core -am       # test one module (and the modules it depends on)
./mvnw package                 # build server/target/chat-0.0.1-SNAPSHOT.jar
java -jar server/target/chat-0.0.1-SNAPSHOT.jar
```

> ⚠️ The app and the `contextLoads` test won't start until a database driver and
> `spring.datasource.*` settings are added, because JPA needs a datasource.

## Configuration

Settings live in `server/src/main/resources/application.yaml`. You can override any of them with
environment variables (Spring relaxed binding, e.g. `SPRING_DATASOURCE_URL`). See
[`.env.example`](.env.example) for the expected variables. For machine-specific overrides,
use `application-local.yaml` (it's gitignored) and run with `--spring.profiles.active=local`.

## Project layout

A multi-module Maven build. Dependencies only go one way: `server` → `core` → `intelligence`.

```
pom.xml          parent POM (Spring Boot parent, module list, shared plugin config)
intelligence/    generic AI platform: LLM client API + Spring Boot auto-configuration.
                 Has no knowledge of this app, so it can be reused in other projects.
core/            business logic: chat services, conversation entities and repositories
server/          runnable Spring Boot app: controllers, SSE streaming, security, config
```

To reuse `intelligence` elsewhere, add the jar as a dependency. Its auto-configuration
registers itself, and you configure it with `intelligence.*` properties (turn it off with
`intelligence.enabled=false`).

## Planned API (draft)

| Method | Path                                  | Description                                |
|--------|---------------------------------------|--------------------------------------------|
| POST   | `/api/conversations`                  | Create a conversation                      |
| GET    | `/api/conversations/{id}/messages`    | List a conversation's messages             |
| POST   | `/api/conversations/{id}/messages`    | Send a message and stream the reply (SSE)  |

## Agentic coding

This repo is set up for AI coding agents such as Claude Code:

- [`CLAUDE.md`](CLAUDE.md): project context, commands, architecture conventions and rules for agents
- [`.claude/settings.json`](.claude/settings.json): shared permission allowlist (Maven and read-only
  git commands) that also blocks agents from reading `.env`
- `.claude/settings.local.json` and `CLAUDE.local.md`: personal overrides, gitignored
- [`.editorconfig`](.editorconfig): consistent formatting across editors and agents
