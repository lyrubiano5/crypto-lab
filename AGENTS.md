# Repository Instructions

## Project

- CryptoLab is a cryptocurrency analysis platform: a Python/FastAPI/pandas backend and a React/Lightweight Charts frontend for support and resistance levels.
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
- Never install anything on the host machine: no pip install, npm install, global tools, or system packages outside a container.
- Dependencies are declared in the project's manifests and installed only inside Docker images.
- Every command (run, test, lint, build) must be executed through Docker or Docker Compose, and documented that way in the README.

## Architecture

- Use a modular architecture. Organize the code by feature/domain module, not by technical layer across the whole project.
- Each module contains its own routes, logic, models, and tests, and exposes a clear interface to the rest of the application.
- Keep modules decoupled: shared code goes in a dedicated common/shared module, not copied between modules.

## Tests

- Follow testing best practices: tests are independent, deterministic, and do not depend on execution order or external services. Mock external APIs.
- Use one test class per endpoint, grouping all the test cases for that endpoint inside its class.
- Fixtures go in conftest.py files, never inside test files:
- One project-level conftest.py for fixtures shared across the whole project.
- One conftest.py per module for fixtures shared only within that module.
- Place each fixture at the narrowest level where it is shared.

## MCP Servers

- Playwright MCP is configured locally for this project in `opencode.json`.
- The server runs with `npx -y @playwright/mcp` and is not added to the global OpenCode configuration.
- The `.playwright-mcp` directory is ignored because it contains local MCP data.

## QA Subagent

- The project-local `qa` subagent reviews implemented specs against their acceptance criteria.
- It reads the code, runs backend tests through Docker, and verifies the frontend with Playwright, including browser console errors and screenshots when needed.
- It may edit only acceptance-criteria checkbox markers in `specs/`; it must not modify code, tests, other spec content, project configuration, or Git state.
- Its report separates criteria into `Meets`, `Fails`, and `Could Not Be Verified`; unverified criteria must never be marked as met.
