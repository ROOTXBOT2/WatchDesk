package com.watchdesk.dto.customer;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomerUpdateRequest {
    @Size(max = 50)
    private String name;
    private String gender;
    private String features;
    private String reason;
}
