package com.expensetracker.app.saga;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "budget_saga_operation")
public class BudgetSagaOperationEntity {

    @Id
    @Column(name = "saga_id")
    private UUID sagaId;

    @Column(name = "budget_id")
    private Long budgetId;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected BudgetSagaOperationEntity() {
    }

    public BudgetSagaOperationEntity(UUID sagaId) {
        this.sagaId = sagaId;
        this.status = "IN_PROGRESS";
        this.createdAt = LocalDateTime.now();
    }

    public void complete(Long budgetId) {
        this.budgetId = budgetId;
        this.status = "COMPLETED";
        this.completedAt = LocalDateTime.now();
    }

    public Long getBudgetId() {
        return budgetId;
    }

    public String getStatus() {
        return status;
    }
}
