package com.expensetracker.app.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties (ignoreUnknown = true)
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
}
