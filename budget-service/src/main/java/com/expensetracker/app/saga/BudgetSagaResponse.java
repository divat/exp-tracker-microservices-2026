package com.expensetracker.app.saga;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.expensetracker.app.domain.BudgetStatus;

public record BudgetSagaResponse(
        Long budgetId,
        Long categoryId,
        LocalDate month,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BudgetStatus     status
) {


}
