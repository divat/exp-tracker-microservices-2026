package com.expensetracker.app.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.expensetracker.app.domain.Expense;

import jakarta.persistence.LockModeType;

public interface JpaExpenseRepository extends JpaRepository<ExpenseEntity, Long> {

    List<ExpenseEntity> findByUserIdAndExpenseDateBetween(
            String userId,
            LocalDate from,
            LocalDate to
    );

    @Query("SELECT COALESCE(SUM(e.amount), 0) "
        + "FROM ExpenseEntity e "
        + "WHERE e.categoryId = :categoryId "
        //+ "AND e.active = true "
        + "AND FUNCTION('YEAR_MONTH', e.expenseDate) = :month")
    BigDecimal sumByCategoryAndMonth(
        Long categoryId,
        YearMonth month
    );

    Optional<ExpenseEntity> findByExpenseId(String id);

    //  @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT e 
        FROM ExpenseEntity e
        WHERE e.id=:expenseId
        """)
    Optional<ExpenseEntity> findByIdForUpdate(@Param("expenseId") Long expenseId);

    Optional<ExpenseEntity> findBySagaId(UUID sagaId);
}
