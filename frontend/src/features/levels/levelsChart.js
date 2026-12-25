import { CandlestickSeries, createChart } from 'lightweight-charts';

export function normalizeCandles(candles) {
  return candles.map((candle) => ({
    time: Math.floor(new Date(candle.open_time).getTime() / 1000),
    open: Number(candle.open),
    high: Number(candle.high),
    low: Number(candle.low),
    close: Number(candle.close),
  }));
}

export function createLevelsChart(container) {
  const chart = createChart(container, {
    autoSize: true,
    layout: {
      background: { color: '#111a1c' },
      textColor: '#d8e5e3',
    },
    grid: {
      vertLines: { color: '#1f3033' },
      horzLines: { color: '#1f3033' },
    },
    timeScale: {
      borderColor: '#3a5558',
      timeVisible: true,
      secondsVisible: false,
    },
    rightPriceScale: {
      borderColor: '#3a5558',
    },
  });
  const levelLines = [];
  const candleSeries = chart.addSeries(CandlestickSeries, {
    upColor: '#80d5bd',
    downColor: '#ef8d8d',
    borderVisible: false,
    wickUpColor: '#80d5bd',
    wickDownColor: '#ef8d8d',
  });

  return {
    setCandles(candles) {
      candleSeries.setData(normalizeCandles(candles));

      if (candles.length > 0) {
        chart.timeScale().fitContent();
      }
    },
    setLevels(supports, resistances) {
      levelLines.forEach((line) => candleSeries.removePriceLine(line));
      levelLines.length = 0;

      supports?.forEach((level) => {
        levelLines.push(candleSeries.createPriceLine({
          price: Number(level.price),
          color: '#7C3AED',
          lineWidth: 2,
          axisLabelVisible: true,
          title: `Support (${level.strength})`,
        }));
      });

      resistances?.forEach((level) => {
        levelLines.push(candleSeries.createPriceLine({
          price: Number(level.price),
          color: '#1D4ED8',
          lineWidth: 2,
          axisLabelVisible: true,
          title: `Resistance (${level.strength})`,
        }));
      });
    },
    remove() {
      chart.remove();
    },
  };
}
