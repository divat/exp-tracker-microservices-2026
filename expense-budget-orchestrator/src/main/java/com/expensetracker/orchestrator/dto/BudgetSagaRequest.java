package com.expensetracker.orchestrator.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record BudgetSagaRequest(
        UUID sagaId,
        Long categoryId,
        LocalDate month,
        BigDecimal expenseAmount,
        BigDecimal limitAmount,
        String userId
) {
}
