import { useEffect, useRef, useState } from 'react';
import { DayPicker, TZDate } from 'react-day-picker';
import 'react-day-picker/style.css';

import { DAYS_TO_SHOW } from './config.js';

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

export default function App() {
  const [selectedDay, setSelectedDay] = useState('');
  const [isCalendarOpen, setIsCalendarOpen] = useState(false);
  const calendarRef = useRef(null);
  const today = getUtcToday();
  const firstSelectableDay = new TZDate(
    today.getUTCFullYear(),
    today.getUTCMonth(),
    today.getUTCDate() - DAYS_TO_SHOW + 1,
    'UTC',
  );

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

  return (
    <main className="page-shell">
      <div className="dashboard">
        <p className="eyebrow">Market structure lab</p>
        <h1>CryptoLab</h1>

        <section className="analysis-card" aria-label="Market analysis">
          <div className="controls">
            <label>
              Currency
              <select defaultValue="Bitcoin">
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

            <button type="button">Calculate</button>
          </div>

          <div className="price-panel" aria-label="Price chart area" />
        </section>
      </div>
    </main>
  );
}
