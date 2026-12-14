package com.expensetracker.app.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service 
public class ConnectionPoolTestService {

    private final JdbcTemplate jdbcTemplate;

    public ConnectionPoolTestService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional 
    public String testConnection() {    

        String threadName = Thread.currentThread().getName();

        long start = System.currentTimeMillis();

        try {
            jdbcTemplate.queryForObject(
                    "SELECT pg_sleep(8)",
                    Void.class
            );

        } catch (Exception e) {
            System.err.println("Exception occurred while processing :: " + e.getStackTrace());
        } finally {
            long duration = System.currentTimeMillis() - start;

            System.out.println(
                    "Thread: " + threadName +
                    " | DB operation duration: " + duration + " ms"
            );
        }   
        
        return "DB operation completed by " + threadName; 
    }

    /*public Map<String, Object> getPoolStatistics() {

        HikariPoolMXBean pool = jdbcTemplate
                dataSource.getHikariPoolMXBean();

        Map<String, Object> statistics = new LinkedHashMap<>();

        statistics.put("totalConnections",
                pool.getTotalConnections());

        statistics.put("activeConnections",
                pool.getActiveConnections());

        statistics.put("idleConnections",
                pool.getIdleConnections());

        statistics.put("threadsAwaitingConnection",
                pool.getThreadsAwaitingConnection());

        return statistics;
    }*/

}
