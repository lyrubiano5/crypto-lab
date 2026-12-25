package com.cryptolab.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BinanceClientTest {

    private HttpServer server;
    private String requestUri;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/v3/klines", this::handleRequest);
        server.start();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void requestsOneUtcDayOfBitcoinCandles() {
        BinanceClient client = new BinanceClient("http://localhost:" + server.getAddress().getPort());

        String response = client.fetchCandles(LocalDate.of(2026, 12, 22));

        assertEquals("[]", response);
        assertEquals(
                "/api/v3/klines?symbol=BTCUSDT&interval=3m&startTime=1797897600000&endTime=1797984000000&limit=1000",
                requestUri);
    }

    private void handleRequest(HttpExchange exchange) throws IOException {
        requestUri = exchange.getRequestURI().toString();
        byte[] response = "[]".getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, response.length);
        try (var outputStream = exchange.getResponseBody()) {
            outputStream.write(response);
        }
    }
}
