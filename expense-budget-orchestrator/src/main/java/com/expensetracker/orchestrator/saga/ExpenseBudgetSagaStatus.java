package com.expensetracker.orchestrator.saga;

public enum ExpenseBudgetSagaStatus {
    STARTED,
    EXPENSE_CREATED,
    BUDGET_CONFIGURED,
    COMPLETED,
    COMPENSATING,
    COMPENSATED,
    FAILED
}
