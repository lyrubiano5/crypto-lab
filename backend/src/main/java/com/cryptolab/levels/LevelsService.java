package com.cryptolab.levels;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class LevelsService {

    private final ObjectMapper objectMapper;

    public LevelsService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<Candle> normalizeCandles(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<Candle> candles = new ArrayList<>();

            for (JsonNode rawCandle : root) {
                candles.add(new Candle(
                        Instant.ofEpochMilli(rawCandle.get(0).longValue()),
                        Double.parseDouble(rawCandle.get(1).asString()),
                        Double.parseDouble(rawCandle.get(2).asString()),
                        Double.parseDouble(rawCandle.get(3).asString()),
                        Double.parseDouble(rawCandle.get(4).asString()),
                        Double.parseDouble(rawCandle.get(5).asString())));
            }

            return candles;
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Malformed Binance candle response", exception);
        }
    }
}
