package com.cryptolab.levels;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class LevelsService {

    public static final double LEVEL_THRESHOLD_PERCENT = 0.002;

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

    public List<Double> findPeakPrices(List<Candle> candles) {
        List<Double> peaks = new ArrayList<>();

        for (int index = 3; index < candles.size() - 3; index++) {
            double high = candles.get(index).high();
            boolean isPeak = true;

            for (int neighbor = index - 3; neighbor <= index + 3; neighbor++) {
                if (neighbor != index && high <= candles.get(neighbor).high()) {
                    isPeak = false;
                    break;
                }
            }

            if (isPeak) {
                peaks.add(high);
            }
        }

        return peaks;
    }

    public List<Double> findValleyPrices(List<Candle> candles) {
        List<Double> valleys = new ArrayList<>();

        for (int index = 3; index < candles.size() - 3; index++) {
            double low = candles.get(index).low();
            boolean isValley = true;

            for (int neighbor = index - 3; neighbor <= index + 3; neighbor++) {
                if (neighbor != index && low >= candles.get(neighbor).low()) {
                    isValley = false;
                    break;
                }
            }

            if (isValley) {
                valleys.add(low);
            }
        }

        return valleys;
    }

    public List<Level> groupLevels(List<Double> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }

        List<Double> sortedCandidates = new ArrayList<>(candidates);
        sortedCandidates.sort(Comparator.naturalOrder());

        List<Level> levels = new ArrayList<>();
        List<Double> currentGroup = new ArrayList<>();
        currentGroup.add(sortedCandidates.getFirst());

        for (int index = 1; index < sortedCandidates.size(); index++) {
            double previousPrice = sortedCandidates.get(index - 1);
            double currentPrice = sortedCandidates.get(index);

            if (currentPrice - previousPrice <= previousPrice * LEVEL_THRESHOLD_PERCENT) {
                currentGroup.add(currentPrice);
            } else {
                levels.add(toLevel(currentGroup));
                currentGroup = new ArrayList<>();
                currentGroup.add(currentPrice);
            }
        }

        levels.add(toLevel(currentGroup));
        return levels;
    }

    private Level toLevel(List<Double> prices) {
        double sum = prices.stream().mapToDouble(Double::doubleValue).sum();
        return new Level(sum / prices.size(), prices.size());
    }
}
