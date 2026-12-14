package com.expensetracker.app.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseCreatedKafkaEvent(
        String eventId,
        String eventType,
        String expenseId,
        String userId,
        Long categoryId,
        BigDecimal amount,
        LocalDate expenseDate,
        Instant occurredAt
) {
    public static ExpenseCreatedKafkaEvent create(
        String expenseId,
            String userId,
            Long categoryId,
            BigDecimal amount,
            LocalDate expenseDate ) {
        return new ExpenseCreatedKafkaEvent(UUID.randomUUID().toString(),
                "ExpenseCreated",
                expenseId,
                userId,
                categoryId,
                amount,
                expenseDate,
                Instant.now());
    }

}
