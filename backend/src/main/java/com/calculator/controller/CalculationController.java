package com.calculator.controller;

import com.calculator.dto.CalculationRequest;
import com.calculator.dto.CalculationResponse;
import com.calculator.service.CalculationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST controller for saving, retrieving, and deleting MySQL calculation history.
 */
@RestController
@RequestMapping("/api/calculations")
public class CalculationController {

    private final CalculationService calculationService;

    public CalculationController(CalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @PostMapping
    public ResponseEntity<CalculationResponse> saveCalculation(@RequestBody CalculationRequest request) {
        CalculationResponse saved = calculationService.saveCalculation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<CalculationResponse>> getAllCalculations() {
        return ResponseEntity.ok(calculationService.getAllCalculations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CalculationResponse> getCalculationById(@PathVariable Long id) {
        return ResponseEntity.ok(calculationService.getCalculationById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteCalculationById(@PathVariable Long id) {
        calculationService.deleteCalculationById(id);
        return ResponseEntity.ok(Map.of(
                "message", "Calculation deleted.",
                "id", id
        ));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, Object>> clearAllCalculations() {
        long clearedCount = calculationService.clearAllCalculations();
        return ResponseEntity.ok(Map.of(
                "message", "All calculation history cleared.",
                "clearedCount", clearedCount
        ));
    }
}
