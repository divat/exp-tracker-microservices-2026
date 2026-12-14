package com.expensetracker.app.saga;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BudgetSagaOperationRepository
        extends JpaRepository<BudgetSagaOperationEntity, UUID> {

    @Modifying
    @Query(value = """
        INSERT INTO budget_saga_operation
            (saga_id, status, created_at)
        VALUES
            (:sagaId, 'IN_PROGRESS', CURRENT_TIMESTAMP)
        ON CONFLICT (saga_id) DO NOTHING
        """, nativeQuery = true)
    int claimSagaId(@Param("sagaId") UUID sagaId);
}
