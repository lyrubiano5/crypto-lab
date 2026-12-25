package com.cryptolab.levels;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LevelsControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
}
