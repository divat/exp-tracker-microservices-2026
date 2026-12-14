package com.expensetracker.app.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.expensetracker.app.domain.IdempotencyRequestEntity;


public interface JpaIdempotencyRepository extends JpaRepository<IdempotencyRequestEntity, Long> {

    Optional<IdempotencyRequestEntity> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Query(value = """
        INSERT INTO idempotency_requests
            (idempotency_key, request_hash, expense_id, created_at)
        VALUES
            (:key, :requestHash, NULL, CURRENT_TIMESTAMP)
        ON CONFLICT (idempotency_key) DO NOTHING
        """, nativeQuery = true)
    int claimKey(
        @Param("key") String key,
        @Param("requestHash") String requestHash
    );

    @Modifying
    @Query(value = """
        UPDATE idempotency_requests
        SET expense_id = :expenseId
        WHERE idempotency_key = :key
        """, nativeQuery = true)
    int updateExpenseId(
        @Param("key") String key,
        @Param("expenseId") String expenseId
    );
}
