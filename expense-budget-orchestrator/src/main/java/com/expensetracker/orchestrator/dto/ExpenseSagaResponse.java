package com.expensetracker.orchestrator.dto;

import java.time.LocalDate;

public record ExpenseSagaResponse(
        String expenseId,
    Long categoryId,
    double amount,
    LocalDate expenseDate,
    String notes
) {}