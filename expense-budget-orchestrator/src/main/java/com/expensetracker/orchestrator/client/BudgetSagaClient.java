package com.expensetracker.orchestrator.client;


import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.expensetracker.orchestrator.dto.BudgetSagaRequest;
import com.expensetracker.orchestrator.dto.BudgetSagaResponse;
import com.expensetracker.orchestrator.dto.ExpenseBudgetSagaRequest;

@Component
public class BudgetSagaClient {

    private final RestClient budgetRestClient;

    public BudgetSagaClient(RestClient budgetRestClient) {
        this.budgetRestClient = budgetRestClient;
    }

    public BudgetSagaResponse configureBudget(
            BudgetSagaRequest request) {

        return budgetRestClient.post()
                .uri("/api/budgets/saga/configure")
                .body(request)
                .retrieve()
                .body(BudgetSagaResponse.class);
    }
}