package com.watchdesk.service;

import com.watchdesk.entity.Alert;
import com.watchdesk.entity.Branch;
import com.watchdesk.entity.Customer;
import com.watchdesk.entity.User;
import com.watchdesk.exception.ResourceNotFoundException;
import com.watchdesk.repository.AlertRepository;
import com.watchdesk.repository.BranchRepository;
import com.watchdesk.repository.CustomerRepository;
import com.watchdesk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;
    private final CustomerRepository customerRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    @Transactional
    public Alert createAlert(Long customerId, Long branchId, String alertType) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("고객을 찾을 수 없습니다: " + customerId));
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("지점을 찾을 수 없습니다: " + branchId));

        Alert alert = Alert.builder()
                .customer(customer)
                .branch(branch)
                .alertType(alertType != null ? alertType : "manual")
                .build();

        return alertRepository.save(alert);
    }

    @Transactional
    public Alert acknowledge(Long alertId, Long userId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("알림을 찾을 수 없습니다: " + alertId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다: " + userId));

        alert.setAcknowledgedBy(user);
        alert.setAcknowledgedAt(LocalDateTime.now());
        return alertRepository.save(alert);
    }

    public Page<Alert> getAlerts(Pageable pageable) {
        return alertRepository.findAll(pageable);
    }

    public Page<Alert> getAlertsByBranch(Long branchId, Pageable pageable) {
        return alertRepository.findByBranchId(branchId, pageable);
    }

    public Page<Alert> getAlertsByDateRange(LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return alertRepository.findByCreatedAtBetween(from, to, pageable);
    }
}
