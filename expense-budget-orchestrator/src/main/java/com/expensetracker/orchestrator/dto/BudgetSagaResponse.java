package com.expensetracker.orchestrator.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetSagaResponse(
        Long budgetId,
        Long categoryId,
        LocalDate month,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        String status
) {
}