package com.cryptolab.levels;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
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
        verifyNoInteractions(binanceClient);
    }

    @Test
    void rejectsUnsupportedCurrency() throws Exception {
        mockMvc.perform(get("/levels").param("currency", "ETH").param("day", "2026-12-22"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"detail\":\"Invalid currency or day\"}"));
        verifyNoInteractions(binanceClient);
    }

    @Test
    void rejectsInvalidDay() throws Exception {
        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-02-30"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"detail\":\"Invalid currency or day\"}"));
        verifyNoInteractions(binanceClient);
    }

    @Test
    void returnsNormalizedCandlesForSuccessfulBinanceResponse() throws Exception {
        when(binanceClient.fetchCandles(any()))
                .thenReturn("[[1797897600000,\"90000.0\",\"90100.0\",\"89900.0\",\"90050.0\",\"12.5\"]]");

        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-12-22"))
                .andExpect(status().isOk())
                .andExpect(content().json(
                        "{\"candles\":[{\"open_time\":\"2026-12-22T00:00:00Z\",\"open\":90000.0,\"high\":90100.0,\"low\":89900.0,\"close\":90050.0,\"volume\":12.5}],\"supports\":null,\"resistances\":null}"));
        verify(binanceClient).fetchCandles(LocalDate.of(2026, 12, 22));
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

    @Test
    void returnsOneSupportAndOneResistanceFromFixedCandles() throws Exception {
        when(binanceClient.fetchCandles(any())).thenReturn(fixedCandlesWithOneLevelOfEachType());

        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-12-22"))
                .andExpect(status().isOk())
                .andExpect(content().json(
                        "{\"supports\":[{\"price\":80.0,\"strength\":1}],\"resistances\":[{\"price\":110.0,\"strength\":1}]}"));
    }

    @Test
    void returnsBadGatewayForMalformedCandleShape() throws Exception {
        when(binanceClient.fetchCandles(any())).thenReturn("[[1797897600000,\"90000.0\"]]");

        mockMvc.perform(get("/levels").param("currency", "BTC").param("day", "2026-12-22"))
                .andExpect(status().isBadGateway())
                .andExpect(content().json("{\"detail\":\"Error fetching currency data\"}"));
    }

    private String fixedCandlesWithOneLevelOfEachType() {
        return "[[1797897600000,\"100.0\",\"100.0\",\"90.0\",\"100.0\",\"1.0\"],"
                + "[1797897780000,\"100.0\",\"101.0\",\"89.0\",\"100.0\",\"1.0\"],"
                + "[1797897960000,\"100.0\",\"102.0\",\"88.0\",\"100.0\",\"1.0\"],"
                + "[1797898140000,\"100.0\",\"103.0\",\"87.0\",\"100.0\",\"1.0\"],"
                + "[1797898320000,\"100.0\",\"110.0\",\"80.0\",\"100.0\",\"1.0\"],"
                + "[1797898500000,\"100.0\",\"103.0\",\"87.0\",\"100.0\",\"1.0\"],"
                + "[1797898680000,\"100.0\",\"102.0\",\"88.0\",\"100.0\",\"1.0\"],"
                + "[1797898860000,\"100.0\",\"101.0\",\"89.0\",\"100.0\",\"1.0\"],"
                + "[1797899040000,\"100.0\",\"100.0\",\"90.0\",\"100.0\",\"1.0\"]]";
    }
}
