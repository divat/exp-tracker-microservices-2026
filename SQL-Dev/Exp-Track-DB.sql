INSERT INTO public.expenses(
	id, amount, category_code, category_id, created_at, deleted, deleted_at, description, expense_date, expense_id, updated_at, user_id)
	VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

select * from expenses order by created_at desc;

select * from categories;

CREATE TABLE processed_events (
    consumer_name VARCHAR(100) NOT NULL,
    event_id      VARCHAR(100) NOT NULL,
    processed_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_processed_events
        PRIMARY KEY (consumer_name, event_id)
);


create table idempotency_requests(id bigserial primary key, idempotency_key varchar(100) not null, expe);

CREATE DATABASE expense_orchestrator_db;

select * from expenses;


CREATE UNIQUE INDEX uk_expenses_saga_id
ON expenses(saga_id);

CREATE TABLE budget_saga_operation (
    saga_id UUID PRIMARY KEY,
    budget_id UUID,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP
);

select * from flyway_schema_history;