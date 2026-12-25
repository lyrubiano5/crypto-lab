package com.cryptolab.levels;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.time.format.ResolverStyle;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/levels")
public class LevelsController {

    private static final DateTimeFormatter ISO_DATE_FORMATTER =
            DateTimeFormatter.ISO_LOCAL_DATE.withResolverStyle(ResolverStyle.STRICT);

    private final BinanceClient binanceClient;
    private final LevelsService levelsService;

    public LevelsController(BinanceClient binanceClient, LevelsService levelsService) {
        this.binanceClient = binanceClient;
        this.levelsService = levelsService;
    }

    @GetMapping
    public ResponseEntity<?> getLevels(
            @RequestParam(required = false) String currency,
            @RequestParam(required = false) String day) {
        if (!isValidCurrency(currency) || !isValidDay(day)) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid currency or day"));
        }

        try {
            LocalDate selectedDay = LocalDate.parse(day, ISO_DATE_FORMATTER);
            List<Candle> candles = levelsService.normalizeCandles(binanceClient.fetchCandles(selectedDay));

            if (candles.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("No data available for selected day"));
            }

            return ResponseEntity.ok(new LevelsResponse(
                    candles,
                    levelsService.groupLevels(levelsService.findValleyPrices(candles)),
                    levelsService.groupLevels(levelsService.findPeakPrices(candles))));
        } catch (RuntimeException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(new ErrorResponse("Error fetching currency data"));
        }
    }

    private boolean isValidCurrency(String currency) {
        return "BTC".equals(currency);
    }

    private boolean isValidDay(String day) {
        if (day == null || !day.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }

        try {
            LocalDate.parse(day, ISO_DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException exception) {
            return false;
        }
    }
}
