package com.expensetracker.orchestrator.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseBudgetSagaRequest(
        UUID sagaId,
        String categoryCode,
        Long categoryId,
        BigDecimal amount,
        LocalDate expenseDate,
        String expenseNotes,
        BigDecimal monthlyBudgetLimit,
        String userId
) {
        public ExpenseBudgetSagaRequest(UUID sagaId, Long categoryId, BigDecimal amount, 
                LocalDate expenseDate, BigDecimal monthlyBudgetLimit, String userId) {
                this(sagaId, null, categoryId, amount, expenseDate, null, monthlyBudgetLimit, userId);
        }
        
}

