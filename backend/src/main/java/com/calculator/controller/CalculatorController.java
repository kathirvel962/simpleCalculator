package com.calculator.controller;

import com.calculator.dto.CalculateRequest;
import com.calculator.dto.CalculateResponse;
import com.calculator.dto.HealthResponse;
import com.calculator.dto.HistoryEntry;
import com.calculator.service.CalculatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST controller exposing scientific calculator evaluation, history, and health endpoints.
 */
@RestController
@RequestMapping("/api/calculator")
public class CalculatorController {

    private final CalculatorService calculatorService;

    public CalculatorController(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<CalculateResponse> calculate(@RequestBody CalculateRequest request) {
        return ResponseEntity.ok(calculatorService.calculate(request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<HistoryEntry>> getHistory() {
        return ResponseEntity.ok(calculatorService.getHistory());
    }

    @DeleteMapping("/history")
    public ResponseEntity<Map<String, Object>> clearHistory() {
        int clearedCount = calculatorService.clearHistory();
        return ResponseEntity.ok(Map.of(
                "message", "Calculation history cleared.",
                "clearedCount", clearedCount
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(calculatorService.getHealth());
    }
}
