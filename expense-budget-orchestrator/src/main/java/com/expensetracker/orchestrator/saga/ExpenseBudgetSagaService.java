package com.expensetracker.orchestrator.saga;

import com.expensetracker.orchestrator.client.ExpenseSagaClient;
import com.expensetracker.orchestrator.client.BudgetSagaClient;
import com.expensetracker.orchestrator.dto.ApiResponse;
import com.expensetracker.orchestrator.dto.BudgetSagaRequest;
import com.expensetracker.orchestrator.dto.BudgetSagaResponse;
import com.expensetracker.orchestrator.dto.ExpenseBudgetSagaRequest;
import com.expensetracker.orchestrator.dto.ExpenseSagaRequest;
import com.expensetracker.orchestrator.dto.ExpenseSagaResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpenseBudgetSagaService {

    private final ExpenseSagaClient expenseSagaClient;
    private final BudgetSagaClient budgetSagaClient;

    public ExpenseBudgetSagaResponse execute(
            ExpenseBudgetSagaRequest request) {

        UUID sagaId = UUID.randomUUID();
        String idempotencyKey = UUID.randomUUID().toString();

        String expenseId = null;

        try {

            // STEP 1: Create expense
            ExpenseSagaResponse expense =
                    expenseSagaClient.createExpense(
                            toExpenseRequest(request),
                            idempotencyKey,
                            sagaId
                    );

            if (expense == null || expense.expenseId() == null) {
                throw new IllegalStateException(
                        "Expense creation returned no expense ID"
                );
            }

            expenseId = expense.expenseId();
            
            // STEP 2: Configure budget
            /*ExpenseBudgetSagaRequest budgetRequest =
                    new ExpenseBudgetSagaRequest(
                            sagaId,
                            request.categoryId(),
                            request.amount(),
                            request.expenseDate().withDayOfMonth(1),
                            request.monthlyBudgetLimit(),
                            "Diva-001"
                    );
            */

            BudgetSagaRequest budgetRequest =
                new BudgetSagaRequest(
                        sagaId,
                        request.categoryId(),
                        request.expenseDate().withDayOfMonth(1),
                        request.amount(),
                        request.monthlyBudgetLimit(),
                        request.userId()
                );                                                                                                                                              

            BudgetSagaResponse budget =
                    budgetSagaClient.configureBudget(budgetRequest);

            if (budget == null || budget.budgetId() == null) {
                throw new IllegalStateException(
                        "Budget configuration returned no budget ID"
                );
            }

            // STEP 3: Saga completed
            return new ExpenseBudgetSagaResponse(
                    sagaId,
                    expenseId,
                    ExpenseBudgetSagaStatus.COMPLETED,
                    "Expense created and budget configured successfully"
            );

        } catch (RestClientException | IllegalStateException exception) {

            // STEP 4: Compensate expense
            if (expenseId != null) {

                try {
                    expenseSagaClient.compensateExpense(sagaId);

                    return new ExpenseBudgetSagaResponse(
                            sagaId,
                            expenseId,
                            ExpenseBudgetSagaStatus.COMPENSATED,
                            "Budget configuration failed. Expense was compensated."
                    );

                } catch (RestClientException compensationException) {

                    return new ExpenseBudgetSagaResponse(
                            sagaId,
                            expenseId,
                            ExpenseBudgetSagaStatus.COMPENSATING,
                            "Compensation is pending and requires retry."
                    );
                }
            }

            return new ExpenseBudgetSagaResponse(
                    sagaId,
                    null,
                    ExpenseBudgetSagaStatus.FAILED,
                    "Expense creation failed: " + exception.getMessage()
            );
        }
    }

    private ExpenseSagaRequest toExpenseRequest(
            ExpenseBudgetSagaRequest request) {

        return new ExpenseSagaRequest(
                request.categoryCode(),
                request.amount(),
                request.expenseDate(),
                request.expenseNotes(),
                request.categoryId()
        );
    }
}