package com.watchdesk.service;

import com.watchdesk.repository.AlertRepository;
import com.watchdesk.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final CustomerRepository customerRepository;
    private final AlertRepository alertRepository;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();

        // Customers by branch
        List<Map<String, Object>> byBranch = customerRepository.countByBranch().stream()
                .map(row -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("branchId", row[0]);
                    m.put("count", row[1]);
                    return m;
                }).toList();
        stats.put("customersByBranch", byBranch);

        // Customers by month (last 12 months)
        LocalDateTime twelveMonthsAgo = LocalDateTime.now().minusMonths(12);
        List<Map<String, Object>> byMonth = customerRepository.countByMonth(twelveMonthsAgo).stream()
                .map(row -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("month", row[0] != null ? row[0].toString() : null);
                    m.put("count", row[1]);
                    return m;
                }).toList();
        stats.put("customersByMonth", byMonth);

        // Alerts by branch (last 30 days)
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<Map<String, Object>> alertsByBranch = alertRepository.countByBranchSince(thirtyDaysAgo).stream()
                .map(row -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("branchId", row[0]);
                    m.put("count", row[1]);
                    return m;
                }).toList();
        stats.put("alertsByBranch", alertsByBranch);

        // Total counts
        stats.put("totalCustomers", customerRepository.count());
        stats.put("totalAlerts", alertRepository.count());

        return stats;
    }
}
