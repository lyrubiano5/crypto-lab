import { useEffect, useRef, useState } from 'react';
import { DayPicker, TZDate } from 'react-day-picker';
import 'react-day-picker/style.css';

import { fetchLevels } from './api.js';
import { createLevelsChart } from './levelsChart.js';
import { DAYS_TO_SHOW } from '../../config.js';

function getUtcToday() {
  const now = new Date();

  return new TZDate(
    now.getUTCFullYear(),
    now.getUTCMonth(),
    now.getUTCDate(),
    'UTC',
  );
}

function formatUtcDate(date) {
  return [date.getUTCFullYear(), date.getUTCMonth() + 1, date.getUTCDate()]
    .map((value, index) => (index === 0 ? value : String(value).padStart(2, '0')))
    .join('-');
}

export default function LevelsPage() {
  const [selectedCurrency, setSelectedCurrency] = useState('Bitcoin');
  const [selectedDay, setSelectedDay] = useState('');
  const [isCalendarOpen, setIsCalendarOpen] = useState(false);
  const [status, setStatus] = useState('idle');
  const [candles, setCandles] = useState([]);
  const [supports, setSupports] = useState(null);
  const [resistances, setResistances] = useState(null);
  const [errorMessage, setErrorMessage] = useState('');
  const calendarRef = useRef(null);
  const chartContainerRef = useRef(null);
  const chartRef = useRef(null);
  const hasPlottedData = status === 'success' && candles.length > 0;
  const today = getUtcToday();
  const firstSelectableDay = new TZDate(
    today.getUTCFullYear(),
    today.getUTCMonth(),
    today.getUTCDate() - DAYS_TO_SHOW + 1,
    'UTC',
  );

  useEffect(() => {
    chartRef.current = createLevelsChart(chartContainerRef.current);

    return () => {
      chartRef.current?.remove();
      chartRef.current = null;
    };
  }, []);

  useEffect(() => {
    chartRef.current?.setCandles(candles);
  }, [candles]);

  useEffect(() => {
    chartRef.current?.setLevels(supports, resistances);
  }, [supports, resistances]);

  useEffect(() => {
    function closeCalendarOnOutsideClick(event) {
      if (!calendarRef.current?.contains(event.target)) {
        setIsCalendarOpen(false);
      }
    }

    function closeCalendarOnEscape(event) {
      if (event.key === 'Escape') {
        setIsCalendarOpen(false);
      }
    }

    document.addEventListener('mousedown', closeCalendarOnOutsideClick);
    document.addEventListener('keydown', closeCalendarOnEscape);

    return () => {
      document.removeEventListener('mousedown', closeCalendarOnOutsideClick);
      document.removeEventListener('keydown', closeCalendarOnEscape);
    };
  }, []);

  async function handleCalculate() {
    setStatus('loading');
    setCandles([]);
    setSupports(null);
    setResistances(null);
    setErrorMessage('');

    try {
      const result = await fetchLevels(selectedCurrency, selectedDay);

      setCandles(result.candles ?? []);
      setSupports(result.supports ?? null);
      setResistances(result.resistances ?? null);
      setStatus('success');
    } catch (error) {
      setErrorMessage(error.message);
      setStatus('error');
    }
  }

  return (
    <main className="page-shell">
      <div className="dashboard">
        <p className="eyebrow">Market structure lab</p>
        <h1>CryptoLab</h1>

        <section className="analysis-card" aria-label="Market analysis">
          <div className="controls">
            <label>
              Currency
              <select
                value={selectedCurrency}
                onChange={(event) => setSelectedCurrency(event.target.value)}
              >
                <option value="Bitcoin">Bitcoin</option>
              </select>
            </label>

            <div className="day-picker" ref={calendarRef}>
              <span className="field-label">Recent day</span>
              <button
                type="button"
                aria-expanded={isCalendarOpen}
                aria-haspopup="dialog"
                onClick={() => setIsCalendarOpen((isOpen) => !isOpen)}
              >
                {selectedDay || 'Select a day'}
              </button>

              {isCalendarOpen && (
                <div role="dialog" aria-label="Choose a recent day">
                  <DayPicker
                    mode="single"
                    timeZone="UTC"
                    defaultMonth={today}
                    selected={selectedDay ? new TZDate(`${selectedDay}T00:00:00Z`, 'UTC') : undefined}
                    onSelect={(date) => {
                      if (date) {
                        setSelectedDay(formatUtcDate(date));
                        setIsCalendarOpen(false);
                      }
                    }}
                    disabled={[{ before: firstSelectableDay }, { after: today }]}
                  />
                </div>
              )}
            </div>

            <button type="button" onClick={handleCalculate} disabled={status === 'loading'}>
              Calculate
            </button>
          </div>

          {status === 'loading' && (
            <p className="request-status" role="status">Loading levels...</p>
          )}

          {status === 'error' && (
            <p className="request-status request-error" role="alert">{errorMessage}</p>
          )}

          <div className={`price-panel${hasPlottedData ? '' : ' price-panel--blank'}`} aria-label="Price chart area">
            {hasPlottedData && (
              <div className="chart-legend" aria-label="Chart legend">
                <span>
                  <span className="legend-swatch support-swatch" aria-hidden="true" />
                  Support
                </span>
                <span>
                  <span className="legend-swatch resistance-swatch" aria-hidden="true" />
                  Resistance
                </span>
              </div>
            )}
            <div ref={chartContainerRef} className="chart-canvas" aria-label="Price chart" />
          </div>
        </section>
      </div>
    </main>
  );
}
