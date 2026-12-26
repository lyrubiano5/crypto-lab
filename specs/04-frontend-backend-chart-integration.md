# SPEC 04 — Frontend Backend Chart Integration

> **Status:** Implemented
> **Depends on:** SPEC 02, SPEC 03
> **Date:** 2026-12-22
> **Objective:** Connect the analysis page to the levels endpoint and render returned Bitcoin candles, support levels, resistance levels, loading states, and backend errors.

## Scope

**In:**

- Connect the existing frontend analysis page to `GET /levels`.
- Install Lightweight Charts inside the frontend Docker image.
- Add a Vite development proxy that forwards `/levels` to the backend service.
- Send the selected currency as `BTC` and the selected UTC day as `YYYY-MM-DD` query parameters.
- Call the endpoint when the user clicks `Calculate`.
- Show a loading state while the request is pending and disable `Calculate` during loading.
- Clear the existing chart before loading a new result.
- Render returned candles as a Lightweight Charts candlestick series.
- Render each support and resistance as a full-width horizontal line.
- Use accessible contrasting colors for the level lines: purple `#7C3AED` for supports and blue `#1D4ED8` for resistances.
- Show a legend inside the chart panel at the top.
- Show the backend `detail` message exactly above the blank chart when the request fails.
- Keep the chart panel blank when the endpoint returns no candles or an error.

**Out of scope (for future specs):**

- Backend changes, endpoint changes, or changes to the support and resistance algorithm.
- Additional currencies or currency mapping beyond the existing Bitcoin-to-BTC mapping.
- Persistence, caching, authentication, chart export, zoom presets, and real-time updates.
- Editing or recalculating levels in the frontend.
- Frontend linting or a new frontend test framework.

## Data model

The page adds request and chart state to the existing analysis page:

~~~js
const analysisState = {
  selectedCurrency: "Bitcoin",
  selectedDay: "",
  status: "idle",
  candles: [],
  supports: null,
  resistances: null,
  errorMessage: "",
};
~~~

The frontend maps the visible `Bitcoin` selection to the API value `BTC`. The request URL has this shape:

~~~text
/levels?currency=BTC&day=2026-12-22
~~~

Each candle is converted to the Lightweight Charts candlestick format using `open_time` converted to a UTC Unix timestamp in seconds, including the time component, and the API's numeric `open`, `high`, `low`, and `close` values. Every received three-minute candle is rendered as a separate candlestick. Each non-null support or resistance item creates one horizontal price line using its `price` and `strength` values. The strength is displayed in the line label or legend entry when supported by the chart implementation.

The visible request states are `idle`, `loading`, `success`, and `error`. A new request resets the chart data before entering `loading`. An error or a successful response with no candles leaves the chart panel without plotted data. A successful response with candles but no supports or resistances still renders the candles without level lines.

## Implementation plan

1. Install Lightweight Charts inside the frontend Docker image and add the frontend levels API module in `frontend/src/features/levels/api.js` with the Bitcoin-to-BTC mapping and UTC day query construction; verify the module produces the defined request URL without changing the backend.
2. Add request and chart state handling to `frontend/src/features/levels/LevelsPage.jsx`; verify clicking `Calculate` enters loading, disables the button, and clears previous chart data.
3. Add the Vite development proxy for `/levels` to the backend service and add the Lightweight Charts candlestick series in `frontend/src/features/levels/levelsChart.js`; verify normalized API candles render with separate UTC Unix-second timestamps and their received OHLC values.
4. Add support and resistance horizontal lines with accessible purple and blue colors, plus the in-chart legend; verify each returned level is rendered across the chart width with the correct type color.
5. Add success, empty, loading, and error presentation styles in `frontend/src/features/levels/LevelsPage.css`; verify the loading state, exact error message above the blank chart, blank no-candles state, and candles-without-levels state are visible and responsive.
6. Wire the existing SPEC 02 page to the levels feature without changing the backend; verify the selected day and Bitcoin currency are sent to `/levels` only after `Calculate` is clicked.
7. Run the containerized frontend build and manually verify successful data, no candles, candles without levels, backend error, loading, repeated calculation, and responsive chart states using mocked frontend responses.

## Acceptance criteria

- [x] Clicking `Calculate` calls `GET /levels?currency=BTC&day=YYYY-MM-DD` with the selected UTC day.
- [x] The visible `Bitcoin` selection is sent as the API value `BTC`.
- [x] The `Calculate` button is disabled while the request is pending.
- [x] Starting a new request clears all previously plotted candles and levels.
- [x] The loading state is visible while the request is pending.
- [x] Successful candles render as a Lightweight Charts candlestick series using the received OHLC values.
- [x] All returned three-minute candles of the selected day render separately, each with its `open_time` converted to a UTC Unix timestamp in seconds, including the time component.
- [x] The Vite development proxy forwards `/levels` requests to the backend service without backend changes.
- [x] Support levels render as full-width horizontal lines in purple `#7C3AED`.
- [x] Resistance levels render as full-width horizontal lines in blue `#1D4ED8`.
- [x] The chart panel contains a legend explaining the support and resistance colors.
- [x] A successful response with candles but no supports or resistances renders the candles without level lines.
- [x] A successful response with no candles leaves the chart panel blank.
- [x] A backend error leaves the chart panel blank.
- [x] A backend error displays its exact `detail` message above the blank chart.
- [x] Candle timestamps use UTC Unix seconds, including each candle's time, and do not use the browser or server local time zone.
- [x] The existing page remains usable on desktop and mobile viewport widths.
- [x] The frontend build completes successfully inside its Docker container.
- [x] No backend files or backend behavior are changed by this spec.

## Decisions

- **Yes:** Call the existing `GET /levels` endpoint only when `Calculate` is clicked. The page does not fetch automatically on load.
- **Yes:** Install Lightweight Charts inside the frontend Docker image. The chart dependency must be available through the project's containerized workflow.
- **Yes:** Use a Vite development proxy for `/levels`. The frontend can reach the backend service without changing the backend or exposing cross-origin details to the page.
- **Yes:** Map the visible `Bitcoin` option to `BTC`. This matches the backend query contract while keeping the existing user-facing label.
- **Yes:** Use a candlestick chart. The endpoint already returns open, high, low, and close values, and Lightweight Charts supports this representation.
- **Yes:** Render levels as full-width horizontal lines. This represents support and resistance prices directly across the displayed period.
- **Yes:** Use accessible contrasting purple and blue colors. Supports use `#7C3AED`; resistances use `#1D4ED8`.
- **Yes:** Place the legend inside the chart panel at the top. The explanation remains adjacent to the plotted lines.
- **Yes:** Clear the chart and disable Calculate while loading. This prevents stale results and overlapping requests.
- **Yes:** Display the backend `detail` message exactly. The frontend preserves the API error contract instead of replacing it with another message.
- **Yes:** Keep the chart blank only when there are no candles or the request fails. Candles remain visible when the response has no supports or resistances.
- **No:** Add frontend calculation logic. Support and resistance values come from the backend endpoint.
- **No:** Modify the backend. This spec consumes the contracts from SPEC 03.
- **No:** Add persistence or real-time updates. Both require separate product decisions.

## Risks

| Risk | Mitigation |
| --- | --- |
| A slow request could leave users unsure whether Calculate was accepted. | Show a visible loading state and disable the button until the request settles. |
| A failed request could leave stale chart data visible. | Clear candles and levels before every request and keep the chart blank in the error state. |
| Chart libraries may interpret timestamps in the browser's local time zone. | Convert every API `open_time` explicitly to a UTC Unix timestamp in seconds, including the time component. |
| A response may contain null supports or resistances. | Render each level collection conditionally and keep candle rendering independent of level rendering. |

## What is **not** in this spec

- Backend changes or changes to the `/levels` response.
- Support and resistance calculations in the frontend.
- Additional currencies, persistence, real-time data, chart export, or authentication.

Each deferred capability belongs in a later spec.
