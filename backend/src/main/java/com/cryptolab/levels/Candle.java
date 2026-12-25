package com.cryptolab.levels;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record Candle(
        @JsonProperty("open_time") Instant openTime,
        double open,
        double high,
        double low,
        double close,
        double volume) {}
