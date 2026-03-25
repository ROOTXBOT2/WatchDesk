package com.watchdesk.service;

import com.watchdesk.dto.customer.CustomerResponse;
import com.watchdesk.dto.customer.CustomerSyncResponse;
import com.watchdesk.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SyncService {

    private final CustomerRepository customerRepository;

    public CustomerSyncResponse getChangesSince(LocalDateTime since) {
        List<CustomerResponse> customers = customerRepository.findUpdatedSince(since)
                .stream()
                .map(CustomerResponse::from)
                .toList();

        return CustomerSyncResponse.builder()
                .syncTimestamp(LocalDateTime.now())
                .customers(customers)
                .totalCount(customers.size())
                .build();
    }
}
