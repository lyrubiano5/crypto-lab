package com.cryptolab.levels;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LevelsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BinanceClient binanceClient;

    @Test
    void rejectsMissingParameters() throws Exception {
        mockMvc.perform(get("/levels"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"detail\":\"Invalid currency or day\"}"));
    }

    @Test
    void rejectsUnsupportedCurrency() throws Exception {
        mockMvc.perform(get("/levels").param("currency", "ETH").param("day", "2026-12-22"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"detail\":\"Invalid currency or day\"}"));
    }

    @Test
    void rejectsInvalidDay() throws Exception {
        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-02-30"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"detail\":\"Invalid currency or day\"}"));
    }

    @Test
    void returnsNormalizedCandlesForSuccessfulBinanceResponse() throws Exception {
        when(binanceClient.fetchCandles(any()))
                .thenReturn("[[1797897600000,\"90000.0\",\"90100.0\",\"89900.0\",\"90050.0\",\"12.5\"]]");

        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-12-22"))
                .andExpect(status().isOk())
                .andExpect(content().json(
                        "{\"candles\":[{\"open_time\":\"2026-12-22T00:00:00Z\",\"open\":90000.0,\"high\":90100.0,\"low\":89900.0,\"close\":90050.0,\"volume\":12.5}],\"supports\":null,\"resistances\":null}"));
    }

    @Test
    void returnsNotFoundForEmptyBinanceResponse() throws Exception {
        when(binanceClient.fetchCandles(any())).thenReturn("[]");

        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-12-22"))
                .andExpect(status().isNotFound())
                .andExpect(content().json("{\"detail\":\"No data available for selected day\"}"));
    }

    @Test
    void returnsBadGatewayForMalformedBinanceResponse() throws Exception {
        when(binanceClient.fetchCandles(any())).thenReturn("malformed");

        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-12-22"))
                .andExpect(status().isBadGateway())
                .andExpect(content().json("{\"detail\":\"Error fetching currency data\"}"));
    }

    @Test
    void returnsBadGatewayForBinanceFailure() throws Exception {
        doThrow(new RuntimeException("Binance unavailable"))
                .when(binanceClient)
                .fetchCandles(any());

        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-12-22"))
                .andExpect(status().isBadGateway())
                .andExpect(content().json("{\"detail\":\"Error fetching currency data\"}"));
    }
}
