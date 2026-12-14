package com.expensetracker.orchestrator.saga;

import java.util.UUID;

public record ExpenseBudgetSagaResponse(
        UUID sagaId,
        String expenseId,
        ExpenseBudgetSagaStatus status,
        String message
) {
}