package com.calculator.controller;

import com.calculator.dto.CalculateRequest;
import com.calculator.service.CalculatorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CalculatorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CalculatorService calculatorService;

    @BeforeEach
    void resetHistory() {
        calculatorService.clearHistory();
    }

    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/calculator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")))
                .andExpect(jsonPath("$.service", is("scientific-calculator-backend")));
    }

    @Test
    void testCalculateAndHistoryLifecycle() throws Exception {
        CalculateRequest req1 = new CalculateRequest("sin(30) + 2^3", "DEG");
        mockMvc.perform(post("/api/calculator/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.formattedResult", is("8.5")))
                .andExpect(jsonPath("$.angleMode", is("DEG")));

        CalculateRequest req2 = new CalculateRequest("5!", "RAD");
        mockMvc.perform(post("/api/calculator/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.formattedResult", is("120")))
                .andExpect(jsonPath("$.angleMode", is("RAD")));

        mockMvc.perform(get("/api/calculator/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].expression", is("5!")))
                .andExpect(jsonPath("$[1].expression", is("sin(30) + 2^3")));

        mockMvc.perform(delete("/api/calculator/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clearedCount", is(2)));

        mockMvc.perform(get("/api/calculator/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testErrorResponsesForInvalidInputs() throws Exception {
        CalculateRequest divZero = new CalculateRequest("10 / 0", "DEG");
        mockMvc.perform(post("/api/calculator/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(divZero)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Division By Zero")));

        CalculateRequest negFactorial = new CalculateRequest("(-4)!", "DEG");
        mockMvc.perform(post("/api/calculator/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(negFactorial)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Math Domain Error")));

        CalculateRequest invalidExpr = new CalculateRequest("2 ++", "DEG");
        mockMvc.perform(post("/api/calculator/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidExpr)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid Expression")));
    }
}
