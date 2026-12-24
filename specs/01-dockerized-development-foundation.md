# SPEC 01 — Dockerized Development Foundation

> **Status:** Approved
> **Depends on:** None
> **Date:** 2026-12-22
> **Objective:** Create a development-only Docker Compose project with a Vite/React frontend, a Spring Boot backend exposing one health endpoint, and containerized startup and verification commands.

## Scope

**In:**

- Add a Docker Compose development stack with separate frontend and backend services.
- Pin the frontend runtime to Node 22 and the backend runtime to Java 21.
- Add a Vite/React frontend that serves a static CryptoLab title on port 5173.
- Add a Spring Boot backend, built with Maven, that serves `GET /health` with the JSON response `{"status":"ok"}` on port 8080.
- Add a backend test using JUnit 5 and Spring `MockMvc`.
- Add containerized frontend build verification.
- Document setup, environment variables, startup, tests, and build commands in `README.md`.

**Out of scope (for future specs):**

- Frontend calls to the backend health endpoint or any other API integration.
- Cryptocurrency data retrieval, candle processing, support and resistance calculations, or chart rendering.
- Persistent storage, authentication, user accounts, production deployment, and monitoring.
- Linting, production Compose configuration, and CI configuration.

## Data model

This foundation introduces no domain data structures. The only HTTP response contract is:

~~~json
{"status":"ok"}
~~~

## Implementation plan

1. Create the backend Maven project with its `pom.xml`, pinned Java 21 Docker image, Spring Boot application class, and a controller for `GET /health`; verify it starts in its container and returns the defined JSON response.
2. Add the health endpoint test using JUnit 5 and Spring `MockMvc`; verify the test runs inside the backend container without external services.
3. Create the Vite/React application with pinned Node 22 Docker image and a static title; configure the Vite development server to listen on the Compose-accessible interface and verify the frontend container serves the page.
4. Add the development `compose.yaml` with frontend and backend services, port mappings `5173:5173` and `8080:8080`, source mounts suitable for development, a named volume for the Maven cache, and only the dependencies required to run each service.
5. Update `README.md` with the project structure, required environment variables, Docker prerequisites, Compose startup command, backend test command, and frontend build command; verify every documented command runs through Docker or Docker Compose.

## Acceptance criteria

- [ ] `docker compose up` starts both the frontend and backend services without requiring host-installed Java, Maven or Node dependencies.
- [ ] The frontend is reachable at `http://localhost:5173` and displays a static CryptoLab title.
- [ ] `GET http://localhost:8080/health` returns HTTP 200 and exactly `{"status":"ok"}` as JSON.
- [ ] The backend health test passes when run inside its Docker container with `mvn test`.
- [ ] The frontend production build completes successfully inside its Docker container.
- [ ] Java 21 and Node 22 are explicitly pinned in the respective Docker configurations.
- [ ] `README.md` documents that no environment variables are required for this foundation, or lists every variable if implementation introduces one.
- [ ] No frontend request is made to the backend health endpoint.
- [ ] No linting command or production deployment configuration is required by this spec.

## Decisions

- **Yes:** Vite + React. It is the smallest current frontend setup for the requested static page.
- **Yes:** Spring Boot with a single `GET /health` endpoint. It matches the repository's stated backend technology and provides a deterministic startup contract.
- **Yes:** Maven. It manages the dependencies, build and tests from a single `pom.xml`.
- **Yes:** Development-only Docker Compose. Production packaging is deferred until deployment requirements exist.
- **Yes:** Separate frontend and backend services with host ports 5173 and 8080. These are the default Vite and Spring Boot ports.
- **Yes:** Java 21 and Node 22. Exact runtime generations are fixed for reproducible development containers.
- **Yes:** JUnit 5 with Spring `MockMvc`. The endpoint test remains deterministic and does not require an external service.
- **No:** Spring Boot Actuator. Its health endpoint returns a different response, and one simple controller is enough.
- **No:** Frontend health polling or API integration. The frontend-backend connection belongs to a later spec.
- **No:** Linting. It was explicitly excluded from the requested verification scope.
- **No:** Cryptocurrency analysis features. This spec establishes only the runnable project foundation.

## Risks

| Risk | Mitigation |
| --- | --- |
| File changes on the host are not reflected in a running development container. | Use development source mounts. Vite reloads automatically; restart the backend service to recompile Java changes. |
| Maven downloads every dependency each time a container starts. | Keep the Maven cache in a named Docker volume. |
| The frontend and backend containers have different dependency installation behavior. | Keep manifests and Dockerfiles owned by their respective services and document the Compose commands used to run them. |
| Future API integration may require browser cross-origin configuration. | Defer CORS and proxy decisions until the frontend-backend integration spec defines the request path. |

## What is **not** in this spec

- Frontend-backend API integration.
- Cryptocurrency analysis or chart functionality.
- Persistence, authentication, production deployment, CI, or linting.

Each deferred capability belongs in a later spec.