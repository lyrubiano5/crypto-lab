# CryptoLab

![CryptoLab chart with support and resistance levels](docs/cryptolab.png)

## Description

A personal platform for analyzing cryptocurrencies with trading techniques.
 
- Analyzes a full day (24 hours) using 3-minute candles.
- Calculates the support and resistance levels of a cryptocurrency for any given day.
- Measures the strength of each level based on how many times the price touched it.
- Draws the levels on an interactive candlestick chart.
 
## Technologies

**Backend**
- Java 21
- Spring Boot 4.2.1
- Maven

**Frontend**
- Node 22
- React 19.3.1
- Vite 8.4.6
 
## Installation

Install Docker Desktop or another Docker installation that provides Docker
Compose v2. No host-installed Java, Maven or Node.js dependencies are required.

## Environment Variables

This development foundation does not require any environment variables.

## How to Run

Build and start the development services:

```sh
docker compose up --build -d
```

The frontend is available at `http://localhost:5173` and the backend health
endpoint is available at `http://localhost:8080/health`.

Stop the development services:

```sh
docker compose down
```

## Tests

Run the backend tests inside its Docker container:

```sh
docker compose run --rm --build backend mvn test
```

## Project Structure

```text
backend/
  src/main/java/     Spring Boot application and health endpoint
  src/test/java/     Backend tests
  pom.xml            Maven dependencies and build configuration
  Dockerfile         Java 21 development image
frontend/
  src/               React application
  Dockerfile         Node 22 development image
  package.json       Frontend dependencies and scripts
compose.yaml         Development Compose services
```

## Frontend Build

Verify the production frontend build inside its Docker container:

```sh
docker compose run --rm --build -v /app/dist frontend npm run build
```
 
## Disclaimer
 
CryptoLab is a personal, educational project. It is not financial advice or an investment recommendation.