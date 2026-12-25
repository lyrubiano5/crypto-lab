# Repository Instructions

## Project

- CryptoLab is a cryptocurrency analysis platform: a Java/Spring Boot backend and a React/Lightweight Charts frontend for support and resistance levels.
- Never commit secrets. .env is ignored; document every required environment variable in the README.

## Language

Everything in the project must be in English, including code, comments, UI text, error messages, specs, documentation, and commit messages.

## Dates and time

All dates and times in the project must be handled in UTC (UTC+0) across the frontend, backend, API, and tests. Never use the browser's or server's local time zone.

## Git

- You may create and switch to branches only when running /spec-impl.
- Never create or amend commits, push or create tags.
- You may edit files and leave the changes uncommitted for the owner to review.

## Docker

- The project must be fully dockerized. Backend, frontend, tests, and any other service run inside Docker containers.
- Never install anything on the host machine: no Java, Maven, npm install, global tools, or system packages outside a container.
- Dependencies are declared in the project's manifests and installed only inside Docker images.
- Every command (run, test, lint, build) must be executed through Docker or Docker Compose, and documented that way in the README.
- Run backend tests only with `docker compose run --rm --build backend mvn test`, which reuses the Maven cache. Do not create separate images with `docker build` for tests.
- Stop the project's services with `docker compose down` only. Never use `--rmi` or `--volumes`, because they delete the project's images and the Maven cache.
- Use temporary Docker containers with `docker run --rm`.
- Remove only the temporary containers and images created during the current verification session.
- Do not remove unrelated Docker containers, images, volumes, or networks.

## Architecture

- Use a modular architecture. Organize the code by feature/domain module, not by technical layer across the whole project.
- Each module is a Java package that contains its own controllers, services, and models, and exposes a clear interface to the rest of the application.
- Tests live in `src/test/java` and mirror the package of the module they test.
- Keep modules decoupled: shared code goes in a dedicated common/shared module, not copied between modules.

## Tests

- Use the JUnit Jupiter version managed by the Spring Boot parent.
- Use Mockito for mocks.
- Follow testing best practices: tests are independent, deterministic, and do not depend on execution order or external services. Mock external APIs.
- Use one test class per endpoint, grouping all the test cases for that endpoint inside its class.
- Shared test data goes in dedicated fixture classes, never inside test classes:
  - Fixtures shared across the whole project go in a common test package.
  - Fixtures shared only within a module go in that module's test package.
  - Place each fixture at the narrowest level where it is shared.

## MCP Servers

- Playwright MCP is configured locally for this project in `opencode.json`.
- The server runs with `npx -y @playwright/mcp` and is not added to the global OpenCode configuration.
- The `.playwright-mcp` directory is ignored because it contains local MCP data.

## QA Subagent

- The project-local `qa` subagent reviews implemented specs against their acceptance criteria.
- After the last step of a spec, stop and ask the owner to review that step, and ask whether you can invoke the `qa` subagent.
- Invoke `qa` only after the owner approves. The owner does not need to call it.
- When `qa` finishes, show the owner its full report table, including the evidence for each criterion. Never summarize it.
- After showing the table, tell the owner to review it and change the spec status to `Implemented`.
- Never change a spec status to `Implemented`. Only the owner does it.
- It reads the code, runs backend tests through Docker, and verifies the frontend with Playwright, including browser console errors and screenshots when needed.
- It may edit only acceptance-criteria checkbox markers in `specs/`; it must not modify code, tests, other spec content, project configuration, or Git state.
- Its report separates criteria into `Passed`, `Failed`, and `Not verified`; unverified criteria must never be marked as passed.
