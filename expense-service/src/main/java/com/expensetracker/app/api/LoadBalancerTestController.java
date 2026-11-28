
package com.expensetracker.app.api;

import java.time.Instant;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class LoadBalancerTestController {

    @Value("${app.instance-id:local}")
    private String instanceId;

    @GetMapping("/slow")
    public Map<String, Object> slow(
            @RequestParam(defaultValue = "10") int seconds) {

        if (seconds < 1 || seconds > 30) {
            throw new IllegalArgumentException(
                    "Seconds must be between 1 and 30");
        }

        Instant startedAt = Instant.now();

        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Request interrupted", ex);
        }

        return Map.of(
                "instanceId", instanceId,
                "requestedDelaySeconds", seconds,
                "startedAt", startedAt.toString(),
                "completedAt", Instant.now().toString()
        );
    }

    @GetMapping("/instance")
    public Map<String, String> instance() {
        return Map.of(
                "instanceId", instanceId,
                "message", "Request handled successfully"
        );
    }
}
