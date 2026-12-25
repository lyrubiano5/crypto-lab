package com.cryptolab.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LevelsDetectionTest {

    @Autowired
    private LevelsService levelsService;

    @Test
    void detectsOnlyStrictPeaksAndValleysWithThreeNeighborsOnEachSide() {
        List<Candle> candles = List.of(
                candle(100.0, 90.0),
                candle(101.0, 89.0),
                candle(102.0, 88.0),
                candle(103.0, 87.0),
                candle(110.0, 80.0),
                candle(103.0, 87.0),
                candle(102.0, 88.0),
                candle(101.0, 89.0),
                candle(100.0, 90.0));

        assertEquals(List.of(110.0), levelsService.findPeakPrices(candles));
        assertEquals(List.of(80.0), levelsService.findValleyPrices(candles));
    }

    @Test
    void excludesCandlesWithoutThreeNeighbors() {
        List<Candle> candles = List.of(
                candle(120.0, 70.0),
                candle(110.0, 80.0),
                candle(105.0, 85.0),
                candle(100.0, 90.0),
                candle(105.0, 85.0),
                candle(110.0, 80.0),
                candle(120.0, 70.0));

        assertEquals(List.of(), levelsService.findPeakPrices(candles));
        assertEquals(List.of(), levelsService.findValleyPrices(candles));
    }

    private static Candle candle(double high, double low) {
        return new Candle(Instant.EPOCH, 0.0, high, low, 0.0, 0.0);
    }
}
