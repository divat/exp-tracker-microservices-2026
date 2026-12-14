package com.expensetracker.app.listeners;

import java.time.LocalDate;
import java.time.YearMonth;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.expensetracker.app.domain.BudgetStatus;
import com.expensetracker.app.event.ExpenseCreatedKafkaEvent;
import com.expensetracker.app.persistence.JpaBudgetRepository;
import jakarta.transaction.Transactional;

@Component
public class BudgetExpenseListener {

    private static final Logger log = LoggerFactory.getLogger(BudgetExpenseListener.class);

    private static final String CONSUMER_NAME = "budget-service";

    private final JpaBudgetRepository budgetRepository;

    public BudgetExpenseListener(JpaBudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    @Transactional
    @KafkaListener(
        topics = "${app.kafka.topics.expenses}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleExpenseCreated(ConsumerRecord<String, ExpenseCreatedKafkaEvent> record) {

       /* log.info(
                "Received ExpenseCreated event. eventId={}, expenseId={}, categoryId={}, amount={}",
                event.eventId(),
                event.expenseId(),
                event.categoryId(),
                event.amount()
        );*/

        /*  boolean firstProcessing =
                eventRepository.claimEvent(
                        CONSUMER_NAME,
                        record.value().eventId()
                );

        if (!firstProcessing) {
            log.info("Duplicate event ignored: {}", record.value().eventId());
            return;
        }*/


        //Test for multiple consumer instances assigning to partitions
        log.info("Instance={}, Partition={}, Offset={}, Key={}",
                System.getProperty("instance-name", "default"),
                record.partition(), record.offset(), record.key()
        );


        YearMonth month = YearMonth.from(record.value().expenseDate());
        LocalDate period = month.atDay(1);

        budgetRepository.findByCategoryIdAndMonthAndActiveTrue(record.value().categoryId(), period)
            .ifPresent(budget -> {

                budget.addToSpentAmount(record.value().amount());
                BudgetStatus previous = budget.getStatus();
                budget.evaluateStatus();

                budgetRepository.save(budget);

                if (budget.getStatus() != previous &&
                   (budget.getStatus() == BudgetStatus.WARNING ||
                    budget.getStatus() == BudgetStatus.EXCEEDED)) {

                    /*eventPublisher.publishEvent(
                        new BudgetThresholdCrossedEvent(
                            budget.getId(),
                            budget.getCategoryId(),
                            budget.getMonth(),
                            budget.getStatus()
                        )
                    );*/
                }
            });
    }


}
