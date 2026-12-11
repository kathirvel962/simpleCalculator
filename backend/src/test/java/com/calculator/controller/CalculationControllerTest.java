package com.calculator.controller;

import com.calculator.dto.CalculationRequest;
import com.calculator.service.CalculationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CalculationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CalculationService calculationService;

    @BeforeEach
    void cleanDatabase() {
        calculationService.clearAllCalculations();
    }

    @Test
    void testCrudLifecycleForCalculations() throws Exception {
        // 1. Save binary operation
        CalculationRequest addReq = new CalculationRequest(12.0, 8.0, "ADD", "12 + 8", 20.0, "20", "DEG");
        MvcResult createRes = mockMvc.perform(post("/api/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.firstOperand", is(12.0)))
                .andExpect(jsonPath("$.secondOperand", is(8.0)))
                .andExpect(jsonPath("$.operation", is("ADD")))
                .andExpect(jsonPath("$.result", is(20.0)))
                .andExpect(jsonPath("$.angleMode", is("DEG")))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createRes.getResponse().getContentAsString());
        long firstId = createdJson.get("id").asLong();

        // 2. Save single-operand scientific operation (secondOperand is null)
        CalculationRequest sinReq = new CalculationRequest(30.0, null, "SIN", "sin(30)", 0.5, "0.5", "DEG");
        mockMvc.perform(post("/api/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sinReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.operation", is("SIN")))
                .andExpect(jsonPath("$.secondOperand").doesNotExist());

        // 3. Get all calculations (newest first)
        mockMvc.perform(get("/api/calculations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].operation", is("SIN")))
                .andExpect(jsonPath("$[1].operation", is("ADD")));

        // 4. Get calculation by ID
        mockMvc.perform(get("/api/calculations/{id}", firstId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) firstId)))
                .andExpect(jsonPath("$.expression", is("12 + 8")));

        // 5. Delete single calculation by ID
        mockMvc.perform(delete("/api/calculations/{id}", firstId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) firstId)));

        mockMvc.perform(get("/api/calculations/{id}", firstId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")));

        // 6. Clear remaining calculations
        mockMvc.perform(delete("/api/calculations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clearedCount", is(1)));

        mockMvc.perform(get("/api/calculations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testInvalidOperationAndDivisionByZeroValidation() throws Exception {
        CalculationRequest badOp = new CalculationRequest(5.0, 2.0, "INVALID_OP", null, 7.0, "7", "DEG");
        mockMvc.perform(post("/api/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badOp)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid Expression")));

        CalculationRequest divZero = new CalculationRequest(10.0, 0.0, "DIVIDE", null, null, null, "DEG");
        mockMvc.perform(post("/api/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(divZero)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Division By Zero")));

        mockMvc.perform(get("/api/calculations/999999"))
                .andExpect(status().isNotFound());
    }
}
