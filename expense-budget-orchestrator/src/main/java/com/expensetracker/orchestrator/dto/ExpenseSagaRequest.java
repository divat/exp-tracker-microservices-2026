package com.expensetracker.orchestrator.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseSagaRequest(
        String categoryCode,
        BigDecimal amount,
        LocalDate expenseDate,
        String notes,
        Long categoryId
        
) {

        public ExpenseSagaRequest(String categoryCode, BigDecimal amount, LocalDate expenseDate, String notes, Long categoryId){
                this.categoryCode = categoryCode;
                this.amount = amount;
                this.expenseDate = expenseDate;
                this.notes = notes;
                this.categoryId = categoryId;
        }
}