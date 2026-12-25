# SPEC 02 — Frontend Analysis Page

> **Status:** Implemented
> **Depends on:** SPEC 01
> **Date:** 2026-12-22
> **Objective:** Add a clean CryptoLab analysis page with a Bitcoin selector, a styled calendar for recent days, an empty price panel, and a non-functional Calculate button.

## Scope

**In:**

- Add the analysis page to the React frontend created by SPEC 01.
- Use a clean dashboard visual treatment with responsive layout and spacing.
- Display the page title `CryptoLab`.
- Add a currency dropdown containing only `Bitcoin`.
- Add a day field that opens a popover calendar, with no initial selection.
- Install `react-day-picker` inside the frontend Docker image for the calendar.
- Enable UTC days from today back through the configured number of days, including today. All other days are disabled.
- Store the initial day-count value `30` in one frontend configuration constant.
- Display the selected day in the field using the ISO `YYYY-MM-DD` format.
- Style the day field and calendar to match the dashboard.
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

The selectable range is derived at render time from the current UTC date and `DAYS_TO_SHOW`. It contains `DAYS_TO_SHOW` days, starting with today in UTC and continuing backward one calendar day at a time. `selectedDay` is stored as a `YYYY-MM-DD` string.

## Implementation plan

1. Add the frontend configuration module containing `DAYS_TO_SHOW = 30`; verify the existing Vite frontend still builds.
2. Implement the page structure in the existing React entry component with the `CryptoLab` title, currency selector, day selector, blank price panel, and enabled `Calculate` button; verify the page renders without backend requests.
3. Install `react-day-picker` inside the frontend Docker image and replace the day selector from step 2 with a field that opens a popover calendar. Calculate the selectable range from the configuration constant using the current UTC date and store the selected day as `YYYY-MM-DD`; verify only the configured days can be selected, no day is initially selected, and choosing a day closes the calendar and shows it in the field.
4. Add clean dashboard styling and responsive layout for the controls, the calendar, and the blank bordered price panel; verify the calendar matches the page and the page remains usable on narrow and wide viewports.
5. Run the containerized frontend build from SPEC 01 and manually verify the visible page states and absence of backend integration.

## Acceptance criteria

- [x] The frontend page displays the title `CryptoLab`.
- [x] The currency dropdown is visible and contains exactly one option: `Bitcoin`.
- [x] The day field is visible and has no selected day on initial page load.
- [x] Clicking the day field opens a popover calendar.
- [x] Choosing a day closes the calendar and displays the day in the field in `YYYY-MM-DD` format.
- [x] The calendar closes without changing the selection when the user presses Escape or clicks outside it.
- [x] The number of selectable days is controlled by one frontend constant named `DAYS_TO_SHOW` whose initial value is `30`.
- [x] Only today in UTC and the prior UTC calendar days within the configured range can be selected. Future and older days are disabled.
- [x] All day calculations use UTC (UTC+0), never the browser's or server's local time zone.
- [x] The calendar uses the same colors, typography, borders, and spacing as the rest of the page, not the default library or browser styles.
- [x] The calendar is fully visible and usable on desktop and mobile viewport widths.
- [x] The Calculate button is visible, enabled, and does not trigger a calculation or visible state change when clicked.
- [x] The price area is visible as a blank bordered box with no plotted data or placeholder text.
- [x] The page uses a clean dashboard layout that remains usable on desktop and mobile viewport widths.
- [x] The frontend makes no HTTP request to the backend.
- [x] The containerized frontend build completes successfully.
- [x] No backend files or backend behavior are changed by this spec.

## Decisions

- **Yes:** Build only the frontend. Backend integration is deferred to a later spec.
- **Yes:** Use a clean dashboard treatment. It provides structure without introducing a trading-terminal visual system before chart requirements exist.
- **Yes:** Use a popover calendar for the day. It is easier to scan than a long list of dates.
- **Yes:** Use `react-day-picker`. It supports disabled days and custom styles.
- **Yes:** Use `DAYS_TO_SHOW` with an initial value of `30`. The count must be configurable without changing the date-generation logic.
- **Yes:** Include today in UTC and count backward by UTC calendar day. This makes the configured value the exact number of selectable days.
- **Yes:** Start with no selected day. The user explicitly requested an empty initial day selection.
- **Yes:** Use UTC dates in ISO `YYYY-MM-DD` format. The format is unambiguous and independent of browser and server time zones.
- **Yes:** Keep the Calculate button enabled and inert. The control is part of the page structure, while its behavior belongs to a later spec.
- **Yes:** Use a blank bordered price panel. It reserves the future chart area without implying chart content.
- **No:** Use a native date input or a dropdown for the day. Their open state cannot be styled consistently across browsers.
- **No:** Add backend calls, charting, price data, or calculations. These require separate behavior and integration decisions.
- **No:** Add more currencies or a persistence layer. Neither is needed for this first page.

## Risks

| Risk | Mitigation |
| --- | --- |
| A future change to the day count could leave the calendar without selectable days. | Keep the count in one named configuration constant and verify the selectable range against it. |
| The calendar library may use the browser's local time zone and shift the selected day. | Configure the calendar in UTC and verify the selected day with the browser in a non-UTC time zone. |
| The empty price panel may be mistaken for a broken chart. | Reserve a clearly bordered, consistently sized panel and defer chart content explicitly to a later spec. |

## What is **not** in this spec

- Backend work or frontend-backend communication.
- Price data, chart rendering, calculations, or support and resistance levels.
- Additional currencies, persistence, validation, loading states, or error handling.

Each deferred capability belongs in a later spec.
