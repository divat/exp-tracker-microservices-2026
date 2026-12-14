# ExpenseCreated Event Contract

## 1. Event Overview

| Property | Value |
|---|---|
| Event name | `ExpenseCreated` |
| Event type | `com.expensetracker.expense.created` |
| Topic | `expenses` |
| Producer | Expense Service |
| Consumers | Budget Service, Notification Service (future) |
| Contract version | 1 |
| Data format | JSON |
| Message key | `userId` |

## 2. Business Meaning

This event is published by Expense Service after a new expense has been successfully persisted.

It informs interested services that a new expense has been created.

**Important:** This event represents a business fact that has already happened. It is not a command asking another service to create an expense.

## 3. Event Payload

| Field | Data type | Required | Description |
|---|---|---|---|
| `eventId` | String | Yes | Unique identifier for this event occurrence |
| `eventType` | String | Yes | Business event name |
| `expenseId` | String | Yes | Unique business identifier of the expense |
| `userId` | String | Yes | Identifier of the expense owner |
| `categoryId` | Long | Yes | Expense category identifier |
| `amount` | Decimal | Yes | Expense amount |
| `expenseDate` | Date | Yes | Date on which the expense occurred, format: `yyyy-MM-dd` |
| `occurredAt` | Timestamp | Yes | UTC timestamp when the event occurred, ISO-8601 format |

## 4. Sample Message

**Kafka key:** `USER_001`

**Kafka value:**

```json
{
  "eventId": "evt-12345",
  "eventType": "ExpenseCreated",
  "expenseId": "exp-98765",
  "userId": "USER_001",
  "categoryId": 10,
  "amount": 1500.00,
  "expenseDate": "2026-12-02",
  "occurredAt": "2026-12-02T10:30:00Z"
}
```

## 5. Consumer Responsibilities

### Budget Service

1. Consume the `ExpenseCreated` event.
2. Identify the applicable budget using the user, category and expense month.
3. Add the expense amount to the budget's spent amount.
4. Recalculate the budget status.
5. If the budget transitions to WARNING or EXCEEDED, publish a `BudgetThresholdCrossed` event to `budget-events`.

### Notification Service (Future)

Can consume this event to generate an expense-created notification.

## 6. Message Ordering

The producer uses `userId` as the Kafka message key.

Consequently, events for the same user are routed to the same partition, assuming the partition count and partitioning strategy remain unchanged.

Kafka preserves ordering within a partition.

## 7. Compatibility Rules

- Do not rename existing fields without checking consumer impact.
- Do not change existing field data types without checking compatibility.
- New fields should be optional or have a safe default where possible.
- Do not remove fields while existing consumers may still depend on them.
- Changes must be reviewed against all registered consumers.

## 8. Ownership

- Contract owner: Expense Service team (producer).
- Consumer compatibility: Each consuming service team.
- Contract changes: Reviewed through Git pull requests.

