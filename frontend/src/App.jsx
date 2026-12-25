export default function App() {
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

            <label>
              Recent day
              <select defaultValue="">
                <option value="" disabled>
                  Select a day
                </option>
              </select>
            </label>

            <button type="button">Calculate</button>
          </div>

          <div className="price-panel" aria-label="Price chart area" />
        </section>
      </div>
    </main>
  );
}
