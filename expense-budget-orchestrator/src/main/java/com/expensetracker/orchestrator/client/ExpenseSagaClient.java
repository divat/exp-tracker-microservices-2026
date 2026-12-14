package com.expensetracker.orchestrator.client;

import java.util.UUID;

import com.expensetracker.orchestrator.dto.ApiResponse;
import com.expensetracker.orchestrator.dto.ExpenseSagaRequest;
import com.expensetracker.orchestrator.dto.ExpenseSagaResponse;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ExpenseSagaClient {

    private final RestClient expenseRestClient;

    public ExpenseSagaClient(RestClient expenseRestClient) {
        this.expenseRestClient = expenseRestClient;
    }

    public ExpenseSagaResponse createExpense(
            ExpenseSagaRequest request,
            String idempotencyKey,
            UUID sagaId) {

        ApiResponse<ExpenseSagaResponse> response = expenseRestClient.post()
                        .uri("/api/expenses/saga")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", idempotencyKey)
                        .header("X-Saga-Id", sagaId.toString())
                        .body(request)
                        .retrieve()
                        .body(new ParameterizedTypeReference<ApiResponse<ExpenseSagaResponse>>() {});
                    
        if (response == null || !response.success() || response.data() == null) {
            String errorMessage = response != null && response.error() != null
                    ? response.error().message()
                    : "Expense Service returned an invalid response";

            throw new IllegalStateException(errorMessage);
        }

        return response.data();
    }

    public void compensateExpense(UUID sagaId) {

        expenseRestClient.post()
                .uri("/api/expenses/saga/{sagaId}/compensate", sagaId)
                .retrieve()
                .toBodilessEntity();
    }
}