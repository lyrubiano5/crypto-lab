# SPEC 03 — Levels Analysis Endpoint

> **Status:** Implemented
> **Depends on:** SPEC 01
> **Date:** 2026-12-22
> **Objective:** Add a UTC-aware backend endpoint that retrieves one day of Bitcoin candles from Binance and returns normalized candles with grouped support and resistance levels.

## Scope

**In:**

- Add `GET /levels` with required query parameters `currency` and `day`.
- Accept `currency=BTC` and request the Binance `BTCUSDT` symbol internally.
- Accept `day` as an ISO `YYYY-MM-DD` UTC calendar date.
- Fetch the complete UTC day with Binance's `3m` klines endpoint and `limit=1000`.
- Normalize successful Binance candles into explicit candle objects.
- Detect peaks using three preceding and three following candles.
- Detect valleys using three preceding and three following candles.
- Exclude the first and last three candles from peak and valley detection.
- Group sorted peak and valley prices using a configurable initial threshold of `0.2%`.
- Return the arithmetic average and strength of each support and resistance group.
- Return `502` with `{"detail":"Error fetching currency data"}` when Binance fails or does not respond.
- Return `404` with `{"detail":"No data available for selected day"}` when Binance succeeds with no candles.
- Return `400` with `{"detail":"Invalid currency or day"}` for missing or unsupported currencies and missing or invalid ISO dates.
- Add deterministic endpoint tests using fixed candles and mocked Binance requests.
- Add Spotless as the backend linter and formatter and run it inside the backend Docker container.

**Out of scope (for future specs):**

- Any frontend changes or frontend-backend integration.
- Currencies other than BTC and the Binance `BTCUSDT` market.
- Price calculations triggered by the frontend Calculate button.
- Chart rendering, persistence, authentication, caching, pagination, and production deployment.
- Real Binance calls from tests.

## Data model

The endpoint returns the following successful response shape:

~~~json
{
  "candles": [
    {
      "open_time": "2026-12-22T00:00:00Z",
      "open": 90000.0,
      "high": 90100.0,
      "low": 89900.0,
      "close": 90050.0,
      "volume": 12.5
    }
  ],
  "supports": [
    {"price": 89500.0, "strength": 2}
  ],
  "resistances": [
    {"price": 90500.0, "strength": 3}
  ]
}
~~~

The `candles` array contains normalized objects with UTC ISO 8601 `open_time` values and numeric `open`, `high`, `low`, `close`, and `volume` fields. The `supports` and `resistances` arrays contain objects with exactly `price` and `strength` fields. A collection with no detected valleys or peaks is `null`.

The response models are Java records:

~~~java
public record Candle(
    @JsonProperty("open_time") Instant openTime,
    double open,
    double high,
    double low,
    double close,
    double volume) {}

public record Level(double price, int strength) {}

public record LevelsResponse(
    List<Candle> candles, List<Level> supports, List<Level> resistances) {}
~~~

The levels configuration contains one threshold constant:

~~~java
public static final double LEVEL_THRESHOLD_PERCENT = 0.002;
~~~

For each sorted candidate after the first, calculate the absolute difference from the previous candidate price. Add the candidate to the previous group when the difference is less than or equal to `previousPrice * LEVEL_THRESHOLD_PERCENT`. Otherwise, start a new group. The level price is the raw arithmetic mean of the candidate prices in the group. The level strength is the number of candidates in the group.

## Implementation plan

1. Add the backend levels module with the `GET /levels` controller, request validation for `currency` and ISO `day`, the response records, and the error response handling; verify invalid requests return `400` without calling Binance.
2. Add the Binance client in the levels module using `GET https://api.binance.com/api/v3/klines` with symbol `BTCUSDT`, interval `3m`, UTC start and end milliseconds, limit `1000`, and a request timeout; the client only makes the request and returns the response. Verify it constructs one complete UTC-day request.
3. Add candle normalization in the levels service for the documented Binance array order and convert candle `open_time` to a UTC ISO 8601 value; verify fixed Binance arrays produce the defined candle objects.
4. Implement strict peak and valley detection in the levels service using three candles on each side and excluding the first and last three candles; verify fixed candle sequences identify only the expected candidates.
5. Implement sorted candidate grouping with `LEVEL_THRESHOLD_PERCENT`, raw arithmetic means, and strength counts; verify one support and one resistance are produced from fixed candles.
6. Add Binance success, empty-response, malformed-response, transport-failure, and endpoint error handling; verify Binance failures return only the custom `502` error and empty days return the custom `404` error.
7. Add endpoint tests in the levels test package using JUnit, `MockMvc`, mocked Binance responses and fixed candles, including one support, one resistance, Binance failure, empty data, malformed data, request parameters, and validation errors; verify no test calls Binance.
8. Add the Spotless Maven plugin to `pom.xml`; run `mvn spotless:apply` and `mvn spotless:check` inside the backend container, then run the backend tests with `mvn test` and verify the endpoint remains runnable.

## Acceptance criteria

- [x] `GET /levels?currency=BTC&day=2026-12-22` is available.
- [x] The endpoint requests Binance with symbol `BTCUSDT`, interval `3m`, UTC day boundaries, and `limit=1000`.
- [x] The endpoint requests exactly one complete UTC calendar day.
- [x] Successful candles contain UTC ISO 8601 `open_time` and numeric `open`, `high`, `low`, `close`, and `volume` fields.
- [x] A peak is a candle whose high is strictly greater than the highs of the three preceding and three following candles.
- [x] A valley is a candle whose low is strictly lower than the lows of the three preceding and three following candles.
- [x] The first and last three candles cannot be detected as peaks or valleys.
- [x] Peaks and valleys are each sorted from lowest price to highest price before grouping.
- [x] The initial grouping threshold is configurable through `LEVEL_THRESHOLD_PERCENT = 0.002`.
- [x] A candidate joins the previous group when its distance from the previous candidate is less than or equal to `previousPrice * LEVEL_THRESHOLD_PERCENT`.
- [x] Each level price is the raw arithmetic mean of its group's candidate prices.
- [x] Each level strength equals the number of peaks or valleys in its group.
- [x] The response contains top-level `candles`, `supports`, and `resistances` fields.
- [x] Supports and resistances contain objects with exactly `price` and `strength`, or are `null` when no corresponding candidates exist.
- [x] Binance failure or timeout returns HTTP `502` with exactly `{"detail":"Error fetching currency data"}`.
- [x] A successful empty Binance response returns HTTP `404` with exactly `{"detail":"No data available for selected day"}`.
- [x] Missing or unsupported currencies and missing or invalid ISO dates return HTTP `400` with exactly `{"detail":"Invalid currency or day"}` without calling Binance.
- [x] The Binance client only makes the request; it contains no user input validation and no level calculations.
- [x] Endpoint tests use fixed candles and never call the real Binance API.
- [x] Tests cover one support, one resistance, Binance failure, empty data, malformed data, request parameters, and validation errors.
- [x] `mvn spotless:check` runs successfully inside the backend Docker container.
- [x] The frontend files are unchanged.

## Decisions

- **Yes:** Use `GET /levels` with `currency` and `day` query parameters. The endpoint is read-only and the request fits naturally in a URL.
- **Yes:** Accept `BTC` publicly and map it to `BTCUSDT` for Binance. Binance requires a trading pair while the public API remains concise.
- **Yes:** Use UTC calendar boundaries and UTC ISO timestamps. The repository-wide rule forbids browser and server local time zones.
- **Yes:** Use Binance interval `3m` and `limit=1000`. One UTC day contains 480 three-minute candles, so pagination is unnecessary.
- **Yes:** Use strict comparisons for peak highs and valley lows. Equal neighboring values do not form a peak or valley.
- **Yes:** Sort both peaks and valleys from low to high. The same deterministic grouping procedure applies to both level types.
- **Yes:** Use an inclusive threshold comparison. A candidate at exactly the threshold joins the previous group.
- **Yes:** Compare each candidate with the previous sorted candidate price. This follows the requested previous-level grouping rule.
- **Yes:** Return raw arithmetic means. The endpoint does not add market-specific rounding.
- **Yes:** Return `null` for a level collection with no detected candidates. This distinguishes absent levels from a populated collection.
- **Yes:** Return `404` for an empty successful Binance day. No market data is different from an upstream request failure.
- **Yes:** Return `502` with a generic detail message for Binance failures. Binance's internal error is not exposed to API consumers.
- **Yes:** Return `400` for invalid input. It is the standard Spring Boot status for invalid request parameters.
- **Yes:** Separate the controller, service, and client. The controller validates input, the service contains the calculations, and the client only calls Binance.
- **Yes:** Use `double` for prices. The levels are analysis values, not money transactions.
- **Yes:** Add Spotless to the backend build. Formatting and linting remain reproducible under the repository's Docker-only rule.
- **No:** Call Binance directly with `BTC`. Binance requires the valid `BTCUSDT` trading pair.
- **No:** Return raw Binance arrays. Normalized objects make the API contract explicit and timezone-aware.
- **No:** Modify the frontend. The endpoint is backend-only and frontend integration belongs to a later spec.

## Risks

| Risk | Mitigation |
| --- | --- |
| Binance returns malformed or incorrectly shaped candle arrays. | Validate the response shape and numeric fields in the service, then convert the failure to the generic upstream error without exposing internal details. |
| A future threshold change alters the number of generated levels. | Keep the threshold in the named `LEVEL_THRESHOLD_PERCENT` constant and cover grouping boundaries with fixed tests. |
| Binance becomes unavailable or times out. | Catch transport and non-success responses and return the defined `502` error. |
| A day request crosses a local timezone boundary. | Construct start and end timestamps explicitly in UTC and test the exact millisecond parameters. |

## What is **not** in this spec

- Frontend changes or frontend-backend integration.
- Support and resistance visualization or chart rendering.
- Currencies other than BTC and markets other than BTCUSDT.
- Persistence, caching, authentication, pagination, and production deployment.

Each deferred capability belongs in a later spec.
