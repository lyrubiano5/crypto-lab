package com.cryptolab.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LevelsServiceTest {

    @Autowired
    private LevelsService levelsService;

    @Test
    void normalizesBinanceCandleArrays() {
        String response = "[[1797897600000,\"90000.0\",\"90100.0\",\"89900.0\",\"90050.0\",\"12.5\",1797897779999,\"1125000.0\",10,\"6.0\",\"540000.0\",\"0\"]]";

        List<Candle> candles = levelsService.normalizeCandles(response);

        assertEquals(
                List.of(new Candle(
                        Instant.parse("2026-12-22T00:00:00Z"),
                        90000.0,
                        90100.0,
                        89900.0,
                        90050.0,
                        12.5)),
                candles);
    }
}
