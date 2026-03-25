package com.watchdesk.dto.customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class CustomerSyncResponse {
    private LocalDateTime syncTimestamp;
    private List<CustomerResponse> customers;
    private int totalCount;
}
