package com.expensetracker.orchestrator.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.expensetracker.orchestrator.dto.ExpenseBudgetSagaRequest;
import com.expensetracker.orchestrator.saga.ExpenseBudgetSagaResponse;
import com.expensetracker.orchestrator.saga.ExpenseBudgetSagaService;

@RestController
@RequestMapping("/api/expense-budget-sagas")
public class ExpenseBudgetSagaController {

    private final ExpenseBudgetSagaService sagaService;

    public ExpenseBudgetSagaController(ExpenseBudgetSagaService sagaService) {
        this.sagaService = sagaService;
    }

    @PostMapping
    public ResponseEntity<ExpenseBudgetSagaResponse> execute(
            @RequestBody ExpenseBudgetSagaRequest request) {

        return ResponseEntity.ok(sagaService.execute(request));
    }
}