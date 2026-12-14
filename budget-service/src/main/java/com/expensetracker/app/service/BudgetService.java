package com.expensetracker.app.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.expensetracker.app.api.BudgetRequest;
import com.expensetracker.app.domain.Budget;
import com.expensetracker.app.domain.BudgetStatus;
import com.expensetracker.app.exception.BudgetNotFoundException;
import com.expensetracker.app.mapper.BudgetMapper;
import com.expensetracker.app.persistence.BudgetEntity;
import com.expensetracker.app.persistence.JpaBudgetRepository;
import com.expensetracker.app.saga.BudgetSagaOperationEntity;
import com.expensetracker.app.saga.BudgetSagaOperationRepository;
import com.expensetracker.app.saga.BudgetSagaRequest;

@Service
@Transactional
public class BudgetService {

    private final JpaBudgetRepository budgetRepository;
    private final BudgetMapper mapper;
    private final BudgetSagaOperationRepository budgetSagaOperationRepository;

    public BudgetService(JpaBudgetRepository budgetRepository, BudgetMapper mapper,
                BudgetSagaOperationRepository budgetSagaOperationRepository
    ) {
        this.budgetRepository = budgetRepository;
        this.mapper = mapper;
        this.budgetSagaOperationRepository = budgetSagaOperationRepository;
    }
    
    public Budget create(BudgetRequest request) {

        budgetRepository
            .findByCategoryIdAndMonthAndActiveTrue(
                request.getCategoryId(),
                request.getMonth()
            )
            .ifPresent(b -> {
                throw new IllegalStateException("Budget already exists");
            });

        BudgetEntity entity = new BudgetEntity();
        entity.setCategoryId(request.getCategoryId());
        entity.setMonth(request.getMonth());
        entity.setLimitAmount(request.getLimitAmount());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUserId(request.getUserId());

        return mapper.toDomain(budgetRepository.save(entity));
       // return enrich(mapper.toDomain(budgetRepository.save(entity)));
    }

    public Budget update(Long id, BudgetRequest request) {
        BudgetEntity entity = budgetRepository
            .findByIdAndActiveTrue(id)
            .orElseThrow(() -> new BudgetNotFoundException(id));

        entity.setLimitAmount(request.getLimitAmount());
        entity.setUpdatedAt(LocalDateTime.now());
        return mapper.toDomain(entity);
       // return enrich(mapper.toDomain(entity));
    }

    public Budget get(Long id) {
        return budgetRepository
                    .findByIdAndActiveTrue(id)
                    .map(mapper::toDomain)
                    .orElseThrow(() -> new BudgetNotFoundException(id));

    }

   /* public List<Budget> getByMonth(YearMonth month) {
        return budgetRepository
            .findByMonthAndActiveTrue(month)
            .stream()
            .map(e -> enrich(mapper.toDomain(e)))
            .toList();
    }*/

    public void delete(Long id) {
        BudgetEntity entity = budgetRepository
            .findByIdAndActiveTrue(id)
            .orElseThrow(() -> new BudgetNotFoundException(id));

        entity.setActive(false);
        entity.setUpdatedAt(LocalDateTime.now());
    }

    public List<Budget> getBudgetsByUserIdAndPeriod(String userId, LocalDate period) {
        return budgetRepository.findByUserIdAndMonthAndActiveTrue(userId, period)
                    .stream()
                    .map(mapper::toDomain)
                    .toList();
    }

    /* ---------- Internal ---------- */
   /* private Budget enrich(Budget budget) {

        BigDecimal spent =
            expenseRepository.sumByCategoryAndMonth(
                budget.getCategoryId(),
                budget.getMonth()
            );

        spent = spent == null ? BigDecimal.ZERO : spent;

        budget.setSpentAmount(spent);
        budget.setRemainingAmount(
            budget.getLimitAmount().subtract(spent)
        );
        budget.setStatus(
            BudgetPolicy.calculateStatus(
                budget.getLimitAmount(),
                spent
            )
        );

        eventPublisher.publishEvent(new BudgetStatusEvaluatedEvent(
                budget.getUserId(),
                budget.getCategoryId(),
                budget.getMonth(),
                budget.getStatus().toString(),
                spent,
                budget.getLimitAmount()));

        return budget;
    } 

    public BigDecimal getSpentAmount(Long categoryId, YearMonth month) {
        BigDecimal spent = expenseRepository.sumByCategoryAndMonth(categoryId, month);
        return spent == null ? BigDecimal.ZERO : spent;
    }

    public BigDecimal getLimitAmount(Long categoryId, YearMonth month) {
        return budgetRepository
            .findByCategoryIdAndMonthAndActiveTrue(categoryId, month)
            .map(BudgetEntity::getLimitAmount)
            .orElse(null);
    } */  

    @Transactional
    public Budget createBudgetSaga(BudgetSagaRequest request) {

        // Step 1: Claim Saga ID
        int claimed = budgetSagaOperationRepository
                .claimSagaId(request.sagaId());

        // Step 2: Duplicate request
        if (claimed == 0) {

            BudgetSagaOperationEntity operation =
                    budgetSagaOperationRepository.findById(request.sagaId())
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Saga operation record not found"));

            if (!"COMPLETED".equals(operation.getStatus())) {
                throw new IllegalStateException(
                        "Saga operation is not completed: " + request.sagaId());
            }

            BudgetEntity existingBudget =
                    budgetRepository.findById(operation.getBudgetId())
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Previously processed budget not found"));

            return mapper.toDomain(existingBudget);
        }

        // Step 3: Execute your existing budget creation/update logic
        Budget entity = findOrCreateAndUpdateBudget(request);

        // Step 4: Mark Saga operation completed
        BudgetSagaOperationEntity operation =
                budgetSagaOperationRepository.findById(request.sagaId())
                        .orElseThrow();

        operation.complete(entity.getId());

        budgetSagaOperationRepository.save(operation);

        return entity;
    }

 
    /**
     * 
     * @param request
     * @return
     */
    public Budget findOrCreateAndUpdateBudget(BudgetSagaRequest request) {

        Optional<BudgetEntity> existingBudget = budgetRepository
            .findByCategoryIdAndMonthAndActiveTrue(
                request.categoryId(),
                request.month()
            );
        BudgetEntity entity;  

        if(existingBudget.isPresent()) {
            // Existing budget: update spent amount
             entity = existingBudget.get();

             entity.addToSpentAmount(request.expenseAmount());
        } else {

            // No existing budget: create a new one
            entity = new BudgetEntity();

            entity.setCategoryId(request.categoryId());
            entity.setMonth(request.month());
            entity.setLimitAmount(request.limitAmount());
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUserId(request.userId());

            // Initialize spent amount with Saga expense amount

            if (request.expenseAmount() == null) {
                throw new IllegalArgumentException(
                        "Expense amount is required for budget configuration"
                );
            }
            entity.setSpentAmount(
                    request.expenseAmount() != null
                    ? request.expenseAmount() : BigDecimal.ZERO
            );
            //entity.setSpentAmount(request.expenseAmount());
         }

            // Evaluate status for both scenarios
            BudgetStatus previous = entity.getStatus();

            entity.evaluateStatus();

            BudgetEntity savedEntity = budgetRepository.save(entity);

            // Notification when status transitions
            if (savedEntity.getStatus() != previous &&
                (savedEntity.getStatus() == BudgetStatus.WARNING ||
                savedEntity.getStatus() == BudgetStatus.EXCEEDED)) {

                // TODO: Publish notification event
            }

        return mapper.toDomain(savedEntity);
    }
}
