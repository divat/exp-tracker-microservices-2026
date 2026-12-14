package com.expensetracker.orchestrator.dto;

public record ApiResponse<T>(
        boolean success,
        T data,
        ApiError error
) {}