/*package com.expensetracker.app.persistence;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository 
@RequiredArgsConstructor 
public class ProcessedEventRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean claimEvent(String consumerName, String eventId) {

        String sql = """
            INSERT INTO processed_events (consumer_name, event_id)
            VALUES (?, ?)
            ON CONFLICT (consumer_name, event_id) DO NOTHING
            """;

        int rowsInserted = jdbcTemplate.update(
            sql,
            consumerName,
            eventId
        );

        return rowsInserted == 1;
    }
}*/