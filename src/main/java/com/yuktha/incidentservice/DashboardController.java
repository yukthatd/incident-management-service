package com.yuktha.incidentservice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final TicketRepository repo;

    public DashboardController(TicketRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        // 1. tickets per status
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Object[] row : repo.countByStatus()) {
            byStatus.put((String) row[0], (Long) row[1]);
        }

        // 2. resolved tickets where the RCA hasn't been shared yet
        long resolvedRcaNotShared = repo.countByStatusAndRcaShared("RESOLVED", false);

        // 3. P1 (severity 1) tickets still open, created more than 4 hours ago
        long p1OpenOver4h = repo.countBySeverityAndStatusNotInAndCreatedAtBefore(
                1, List.of("RESOLVED", "CLOSED"), LocalDateTime.now().minusHours(4));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("countByStatus", byStatus);
        result.put("resolvedRcaNotShared", resolvedRcaNotShared);
        result.put("p1OpenOver4Hours", p1OpenOver4h);
        return result;
    }
}