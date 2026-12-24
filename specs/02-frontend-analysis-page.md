# SPEC 02 — Frontend Analysis Page

> **Status:** Implemented
> **Depends on:** SPEC 01
> **Date:** 2026-12-22
> **Objective:** Add a clean CryptoLab analysis page with Bitcoin and configurable recent-day selectors, an empty price panel, and a non-functional Calculate button.

## Scope

**In:**

- Add the analysis page to the React frontend created by SPEC 01.
- Use a clean dashboard visual treatment with responsive layout and spacing.
- Display the page title `CryptoLab`.
- Add a currency dropdown containing only `Bitcoin`.
- Add a day dropdown with no initial selection.
- Generate UTC day options from today back through the configured number of days, including today.
- Store the initial day-count value `30` in one frontend configuration constant.
- Display day options using the ISO `YYYY-MM-DD` format.
- Add a blank bordered price panel with reserved responsive space for future chart rendering.
- Add an enabled `Calculate` button that has no behavior in this spec.

**Out of scope (for future specs):**

- Any backend changes or API requests.
- Price retrieval, chart rendering, support and resistance calculations, and calculation state.
- Additional currencies, date ranges, persistence, authentication, and user accounts.
- Validation, error messages, loading states, and button behavior beyond rendering the enabled button.
- Linting or a new frontend test framework.

## Data model

The page introduces only local UI configuration and selection state:

```js
const DAYS_TO_SHOW = 30;

const pageState = {
  selectedCurrency: "Bitcoin",
  selectedDay: "",
};
```

The day option list is derived at render time from the current UTC date and `DAYS_TO_SHOW`. It contains `DAYS_TO_SHOW` options, starting with today in UTC and continuing backward one calendar day at a time.

## Implementation plan

1. Add the frontend configuration module containing `DAYS_TO_SHOW = 30`; verify the existing Vite frontend still builds.
2. Implement the page structure in the existing React entry component with the `CryptoLab` title, currency selector, day selector, blank price panel, and enabled `Calculate` button; verify the page renders without backend requests.
3. Generate the day selector options from the configuration constant using the current UTC date and format them as `YYYY-MM-DD`; verify the list starts at today in UTC, contains the configured number of options, and has no initially selected day.
4. Add clean dashboard styling and responsive layout for the controls and blank bordered price panel; verify the page remains usable on narrow and wide viewports.
5. Run the containerized frontend build from SPEC 01 and manually verify the visible page states and absence of backend integration.

## Acceptance criteria

- [ ] The frontend page displays the title `CryptoLab`.
- [ ] The currency dropdown is visible and contains exactly one option: `Bitcoin`.
- [ ] The day dropdown is visible and has no selected day on initial page load.
- [ ] The day option count is controlled by one frontend constant named `DAYS_TO_SHOW` whose initial value is `30`.
- [ ] The day dropdown includes today in UTC and then prior UTC calendar days in descending order.
- [ ] Each day option is displayed in `YYYY-MM-DD` format.
- [ ] All day calculations use UTC (UTC+0), never the browser's or server's local time zone.
- [ ] The Calculate button is visible, enabled, and does not trigger a calculation or visible state change when clicked.
- [ ] The price area is visible as a blank bordered box with no plotted data or placeholder text.
- [ ] The page uses a clean dashboard layout that remains usable on desktop and mobile viewport widths.
- [ ] The frontend makes no HTTP request to the backend.
- [ ] The containerized frontend build completes successfully.
- [ ] No backend files or backend behavior are changed by this spec.

## Decisions

- **Yes:** Build only the frontend. Backend integration is deferred to a later spec.
- **Yes:** Use a clean dashboard treatment. It provides structure without introducing a trading-terminal visual system before chart requirements exist.
- **Yes:** Use `DAYS_TO_SHOW` with an initial value of `30`. The count must be configurable without changing the date-generation logic.
- **Yes:** Include today in UTC and count backward by UTC calendar day. This makes the configured value the exact number of selectable days.
- **Yes:** Start with no selected day. The user explicitly requested an empty initial day selection.
- **Yes:** Use UTC dates in ISO `YYYY-MM-DD` format. The format is unambiguous and independent of browser and server time zones.
- **Yes:** Keep the Calculate button enabled and inert. The control is part of the page structure, while its behavior belongs to a later spec.
- **Yes:** Use a blank bordered price panel. It reserves the future chart area without implying chart content.
- **No:** Add backend calls, charting, price data, or calculations. These require separate behavior and integration decisions.
- **No:** Add more currencies or a persistence layer. Neither is needed for this first page.

## Risks

| Risk | Mitigation |
| --- | --- |
| A future change to the day count could produce an invalid or empty dropdown. | Keep the count in one named configuration constant and verify the generated option count against it. |
| The empty price panel may be mistaken for a broken chart. | Reserve a clearly bordered, consistently sized panel and defer chart content explicitly to a later spec. |

## What is **not** in this spec

- Backend work or frontend-backend communication.
- Price data, chart rendering, calculations, or support and resistance levels.
- Additional currencies, persistence, validation, loading states, or error handling.

Each deferred capability belongs in a later spec.
