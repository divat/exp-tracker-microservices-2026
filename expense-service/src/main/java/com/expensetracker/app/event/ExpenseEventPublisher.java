package com.expensetracker.app.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

//@Slf4j
@Component 
public class ExpenseEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ExpenseEventPublisher.class);

    private final KafkaTemplate<String, ExpenseCreatedKafkaEvent> kafkaTemplate;

    private final String expenseTopic;

    public ExpenseEventPublisher(
                KafkaTemplate<String, ExpenseCreatedKafkaEvent> kafkaTemplate,
                @Value("${app.kafka.topics.expenses}") String expenseTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.expenseTopic = expenseTopic;
    }

    public void publishExpenseCreated(
            String expenseId,
            String userId,
            Long categoryId,
            BigDecimal amount,
            LocalDate expenseDate) {

        ExpenseCreatedKafkaEvent event = ExpenseCreatedKafkaEvent.create(
                        expenseId,
                        userId,
                        categoryId,
                        amount,
                        expenseDate
        );

        // Use userId as the Kafka message key.
        // Events for the same user normally go to the same partition.
        CompletableFuture<SendResult<String, ExpenseCreatedKafkaEvent>> future = kafkaTemplate.send(expenseTopic, userId, event);

        future.whenComplete((result, exception) -> {

            if(exception != null) {
                log.error(
                    "Failed to publish ExpenseCreated event. eventId={}, expenseId={}",
                    event.eventId(), event.expenseId(),exception);

                return;
            }

            RecordMetadata metadata = result.getRecordMetadata();
            log.info(
                    "ExpenseCreated event published successfully. eventId={}, expenseId={}, topic={}, partition={}, offset={}",
                    event.eventId(),
                    event.expenseId(),
                    metadata.topic(),
                    metadata.partition(),
                    metadata.offset()
            );

        });

    }

}
