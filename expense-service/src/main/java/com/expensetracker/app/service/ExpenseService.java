package com.expensetracker.app.service;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.hibernate.StaleObjectStateException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.expensetracker.app.domain.CreateExpenseCommand;
import com.expensetracker.app.domain.Expense;
import com.expensetracker.app.domain.ExpensePolicy;
import com.expensetracker.app.domain.ExpenseRepository;
import com.expensetracker.app.domain.IdempotencyRequestEntity;
import com.expensetracker.app.domain.exception.InvalidExpenseException;
import com.expensetracker.app.event.ExpenseEventPublisher;
import com.expensetracker.app.persistence.ExpenseEntity;
import com.expensetracker.app.persistence.JpaExpenseRepository;
import com.expensetracker.app.persistence.JpaIdempotencyRepository;
import com.expensetracker.app.persistence.mapper.ExpenseMapper;
import com.expensetracker.app.saga.ExpenseCreationMode;
import com.fasterxml.jackson.core.JsonProcessingException;

import jakarta.persistence.OptimisticLockException;
import tools.jackson.databind.ObjectMapper;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpensePolicy expensePolicy;

    private final ExpenseEventPublisher expenseEventPublisher;
    private final JpaIdempotencyRepository idempotencyRepository;
    private final JpaExpenseRepository jpaExpenseRepository;

    private final ObjectMapper objectMapper;

    private final TransactionTemplate transactionTemplate;

    @Value("${app.instance-id}")
    private final String instanceId;

    public ExpenseService(ExpenseRepository expenseRepository, ExpensePolicy expensePolicy,
                ExpenseEventPublisher expenseEventPublisher,
                JpaIdempotencyRepository idempotencyRepository,
                JpaExpenseRepository jpaExpenseRepository,
                ObjectMapper objectMapper,
                @Value("${app.instance-id}") String instanceId,
                PlatformTransactionManager transactionManager){
        this.expenseRepository = expenseRepository;
        this.expensePolicy = expensePolicy;
        this.expenseEventPublisher = expenseEventPublisher;
        this.idempotencyRepository = idempotencyRepository;
        this.jpaExpenseRepository = jpaExpenseRepository;
        this.objectMapper = objectMapper;
        this.instanceId = instanceId;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }
    

    @Transactional
    public Expense createExpense(CreateExpenseCommand createExpense, String idempotencyKey, ExpenseCreationMode mode,
                        UUID sagaId
    ) {

        if (ExpenseCreationMode.SAGA.equals(mode) && sagaId == null) {
            throw new IllegalArgumentException(
                    "Saga ID is required for Saga expense creation"
            );
        }

        if (ExpenseCreationMode.NORMAL.equals(mode) && sagaId != null) {
            throw new IllegalArgumentException(
                    "Saga ID must not be supplied for normal expense creation"
            );
        }
        
        // 1. Check whether this request was already processed.
        String requestHash = generateRequestHash(createExpense);

        //Scoped key to prevent key collision when normal and sage request uses the same key
        String scopedKey = mode.name() + ":" + idempotencyKey;

        int claimed = idempotencyRepository.claimKey(
            scopedKey,
            requestHash
        );

        if(claimed == 0) {

            IdempotencyRequestEntity existing =
                idempotencyRepository
                    .findByIdempotencyKey(scopedKey)
                    .orElseThrow(() ->
                        new IllegalStateException(
                            "Idempotency record not found after key conflict"
                        )
                    );

            // Legacy records created before request_hash was introduced.
            //Check the current request payload and existing payload used with this idempotency key
            //if both are different hash not allowed to use same key for different request
            if(existing.getRequestHash() != null && 
                !existing.getRequestHash().equals(requestHash)){
                
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key already used with a different request payload"
                );

            }
            
            if (existing.getExpenseId() == null) {
                throw new IllegalStateException(
                        "Idempotency record has no associated expense"
                );
            }


            ExpenseEntity expidemp = jpaExpenseRepository.findByExpenseId(existing.getExpenseId())
                            .orElseThrow(() ->  
                                new InvalidExpenseException(
                        "Previously created expense not found"
                                )
                              );
            return ExpenseMapper.toDomain(expidemp);
        }

        // 2. Existing business validation.
        expensePolicy.validateExpenseCreation(createExpense);
        
        // 3. Create expense.
        Expense expense = Expense.create(createExpense.getUserId(), 
                                createExpense.getCategoryId(),
                                createExpense.getCatgId(),
                                createExpense.getAmount(),
                                createExpense.getDate(),
                                createExpense.getNotes(),
                                LocalDate.now(),
                                sagaId
                          );
        
        if (ExpenseCreationMode.SAGA.equals(mode)) {
            expense.setSagaId(sagaId);
        }

        // 4. Save expense.                          
        Expense saved = expenseRepository.save(expense);

        int updated = idempotencyRepository.updateExpenseId(
            scopedKey,
            saved.getId()
        );

        if (updated != 1) {
            throw new IllegalStateException(
                    "Failed to associate idempotency key with expense"
            );
        }

       /*  // 5. Associate idempotency key with the created expense.
        IdempotencyRequestEntity request = new IdempotencyRequestEntity();

        request.setIdempotencyKey(idempotencyKey);
        request.setExpenseId(saved.getId());
        request.setRequestHash(requestHash);
        request.setCreatedAt(LocalDateTime.now());

        idempotencyRepository.save(request);*/

        if(ExpenseCreationMode.NORMAL.equals(mode)) {
            expenseEventPublisher.publishExpenseCreated(
                    saved.getId(),
                    saved.getUserId(),
                    saved.getCatgId(),
                    BigDecimal.valueOf(saved.getAmount()),
                    saved.getExpenseDate()
            );
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public List<Expense> getExpensesForPeriod(String userId, LocalDate from, LocalDate to) {
        return expenseRepository.findByUserAndDateRange(userId, from, to);
    }

    public Page<Expense> getExpenses(Pageable pageable) {
        return expenseRepository.findAll(pageable);
    }

    public List<Expense> getCursorPageExpenses(LocalDate cursor, int limit) {
        return expenseRepository.findNextExpenses(cursor, limit)
                    .stream()
                    .map(ExpenseMapper::toDomain)
                    .toList();
    }

    @Transactional
    public Expense updateExpense(Long expenseId, CreateExpenseCommand updateExpense) {
 
        /*ExpenseEntity entity = expenseRepository.findById(expenseId)
        .orElseThrow(() ->
            new InvalidExpenseException("Expense not found with id :: " + expenseId)
        );*/

        //Pessismistic approach to prevent lost update
        System.out.println("Instance Id - " +instanceId + "is doing the update");
        ExpenseEntity entity = jpaExpenseRepository.findByIdForUpdate(expenseId)
        .orElseThrow(() ->
            new InvalidExpenseException("Expense not found with id :: " + expenseId)
        );

        entity.setAmount(entity.getAmount() + updateExpense.getAmount());
        entity.setCategoryCode(updateExpense.getCategoryId());
        entity.setExpenseDate(updateExpense.getDate());
        entity.setDescription(updateExpense.getNotes());
        entity.setUpdatedAt(LocalDate.now());

        // NO save()
        return ExpenseMapper.toDomain(entity);

    }

    @Transactional
    public void deleteExpense(Long expenseId) {
        ExpenseEntity entity = expenseRepository.findById(expenseId)
        .orElseThrow(() ->
            new InvalidExpenseException("Expense not found with id :: " + expenseId)
        );

        expenseRepository.deleteExpense(entity);
    }

    public Expense updateExpenseOptimistic(Long expenseId, CreateExpenseCommand updateExpense) {
        int maxAttempts = 3;

        for(int attempt =1; attempt <= maxAttempts; attempt++) {
            try {
                return transactionTemplate.execute(status -> {
                    ExpenseEntity entity = jpaExpenseRepository.findById(expenseId)
                    .orElseThrow(() ->
                        new InvalidExpenseException("Expense not found")
                    );

                    entity.setAmount(entity.getAmount() + updateExpense.getAmount());
                    entity.setCategoryCode(updateExpense.getCategoryId());
                    entity.setExpenseDate(updateExpense.getDate());
                    entity.setDescription(updateExpense.getNotes());
                    entity.setUpdatedAt(LocalDate.now());

                    return ExpenseMapper.toDomain(entity);
                });
            }catch(StaleObjectStateException | ObjectOptimisticLockingFailureException | OptimisticLockException ex){
                if (attempt == maxAttempts) {
                    throw ex;
                }
                System.out.println("Retry attempt: " + (attempt + 1));
                System.out.println("Exception :: " +ex);

            }
        }
        throw new IllegalStateException("Expense update failed");
    }

    /**
     * Generate hash for request payload
     * @param command
     * @return
     */
    private String generateRequestHash(CreateExpenseCommand command) {

        try {
            byte[] requestBytes = objectMapper.writeValueAsBytes(command);

            byte[] hashBytes = MessageDigest
                    .getInstance("SHA-256")
                    .digest(requestBytes);

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "Unable to generate request hash", ex
            );
        }
    }

    @Transactional
    public void compensateExpense(UUID sagaId) {

        ExpenseEntity expenseEntity = jpaExpenseRepository
                .findBySagaId(sagaId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Expense not found for Saga ID: " + sagaId
                ));

        if (expenseEntity.isDeleted()) {
            return; // Idempotent compensation
        }

        expenseEntity.compensate();

       // expenseRepository.save(ExpenseMapper.toDomain(expenseEntity));
    }

}
