package com.cryptolab.levels;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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

    @GetMapping
    public ResponseEntity<?> getLevels(
            @RequestParam(required = false) String currency,
            @RequestParam(required = false) String day) {
        if (!isValidCurrency(currency) || !isValidDay(day)) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid currency or day"));
        }

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ErrorResponse("Error fetching currency data"));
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
