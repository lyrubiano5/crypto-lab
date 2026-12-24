---
name: binance-klines
description: Use when fetching historical cryptocurrency candles from Binance's public /api/v3/klines endpoint.
---

# Binance Historical Candles

Use Binance's public REST endpoint:

```text
GET https://api.binance.com/api/v3/klines
```

## Request Contract

Send these query parameters on every request:

- `symbol`: uppercase trading pair such as `BTCUSDT`.
- `interval`: always `3m` for this project.
- `startTime`: inclusive UTC start timestamp in milliseconds.
- `endTime`: final millisecond of the UTC day, in milliseconds; Binance treats
  this boundary as inclusive.
- `limit`: always `1000`.

Requests must cover exactly one complete UTC calendar day. Construct the day
boundaries in UTC, convert both to Unix milliseconds, and do not use local time.
A full day contains 480 three-minute candles, so the project limit is sufficient
for one day without pagination.

Binance requires no API key for this public endpoint. Do not add credentials or
send secrets with the request.

## Response Handling

Binance returns each candle as an array in this order:

```text
[openTime, open, high, low, close, volume, closeTime,
 quoteAssetVolume, numberOfTrades, takerBuyBaseVolume,
 takerBuyQuoteVolume, unused]
```

Preserve the documented field order when decoding. Convert timestamps to the
application's UTC timestamp representation and parse numeric price, volume, and
trade-count values explicitly. Treat non-success HTTP responses, malformed
payloads, and unexpected candle shapes as errors. An empty successful response
is valid and must remain distinguishable from a request failure.

## Testing

Tests must mock the HTTP client and Binance responses. Never call the real
Binance API from tests. Cover at least:

- a successful response with representative candle arrays;
- an empty successful response;
- a Binance or transport error; and
- malformed or incorrectly shaped candle data.

Assert that requests use the expected symbol, `3m` interval, UTC millisecond
day boundaries, and `1000` limit.
