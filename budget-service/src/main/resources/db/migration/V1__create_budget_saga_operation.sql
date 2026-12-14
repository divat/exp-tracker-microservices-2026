CREATE TABLE budget_saga_operation (
    saga_id UUID PRIMARY KEY,
    budget_id UUID,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP
);