package com.expensetracker.orchestrator.dto;

public record ApiError(
        String code,
        String message
) {}