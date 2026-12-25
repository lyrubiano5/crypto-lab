package com.cryptolab.levels;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BinanceClient {

    private static final String SYMBOL = "BTCUSDT";
    private static final String INTERVAL = "3m";
    private static final int LIMIT = 1000;
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final RestClient restClient;

    public BinanceClient(@Value("${binance.base-url:https://api.binance.com}") String baseUrl) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(REQUEST_TIMEOUT);
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    public String fetchCandles(LocalDate day) {
        long startTime = day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long endTime = day.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();

        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v3/klines")
                        .queryParam("symbol", SYMBOL)
                        .queryParam("interval", INTERVAL)
                        .queryParam("startTime", startTime)
                        .queryParam("endTime", endTime)
                .queryParam("limit", LIMIT)
                .build())
                .retrieve()
                .body(String.class);
    }
}
