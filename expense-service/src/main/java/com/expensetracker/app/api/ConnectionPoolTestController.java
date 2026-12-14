package com.expensetracker.app.api;

import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.expensetracker.app.service.ConnectionPoolTestService;

@RestController 
@RequestMapping("/test/pool")
public class ConnectionPoolTestController {

    private  final ConnectionPoolTestService poolTestService;

    public ConnectionPoolTestController(ConnectionPoolTestService poolTestService) {
        this.poolTestService = poolTestService;
    }

    @GetMapping 
    public ResponseEntity<Map<String, Object>> test() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("code", HttpStatus.OK);
        response.put("timestamp", System.currentTimeMillis());
        response.put("data", poolTestService.testConnection());

        System.out.println("Is virtual thread :: " +Thread.currentThread().isVirtual());

        return ResponseEntity.ok(response);
    }

   /* @GetMapping("/stats")
    public Map<String, Object> getPoolStats() {
        return poolTestService.getPoolStatistics();
    }  */

    @GetMapping("/threads")
    public Map<String, Object> inspectThread() throws InterruptedException {

        Thread currentThread = Thread.currentThread();

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("threadName", currentThread.getName());
        result.put("threadId", currentThread.threadId());
        result.put("isVirtual", currentThread.isVirtual());

        result.put("availableProcessors",
                Runtime.getRuntime().availableProcessors());

        result.put("threadCount",
                ManagementFactory.getThreadMXBean().getThreadCount());

        // Simulate a blocking operation for observation
        Thread.sleep(5000);

        return result;
    }

}
