# CryptoLab

## Description

A personal platform for analyzing cryptocurrencies with trading techniques.
 
- Analyzes a full day (24 hours) using 3-minute candles.
- Calculates the support and resistance levels of a cryptocurrency for any given day.
- Measures the strength of each level based on how many times the price touched it.
- Draws the levels on an interactive candlestick chart.
 
## Technologies
 
**Backend**
- Python
- FastAPI
- pandas
 
**Frontend**
- React
- Lightweight Charts
 
## Installation

Install Docker Desktop or another Docker installation that provides Docker
Compose v2. No host-installed Python or Node.js dependencies are required.

## Environment Variables

This development foundation does not require any environment variables.

## How to Run

Build and start the development services:

```sh
docker compose up --build
```

The frontend is available at `http://localhost:5173` and the backend health
endpoint is available at `http://localhost:8000/health`.

## Tests

Run the backend tests inside its Docker container:

```sh
docker compose run --rm backend pytest
```

Run the backend linter and formatter inside its Docker container:

```sh
docker compose run --rm backend ruff check --fix .
docker compose run --rm backend ruff format .
```

## Project Structure

```text
backend/
  app/main.py       FastAPI application and health endpoint
  tests/             Backend tests
  Dockerfile         Python 3.12 development image
frontend/
  src/               React application
  Dockerfile         Node 22 development image
compose.yaml         Development Compose services
```

## Frontend Build

Verify the production frontend build inside its Docker container:

```sh
docker compose run --rm frontend npm run build
```
 
## Disclaimer
 
CryptoLab is a personal, educational project. It is not financial advice or an investment recommendation.
