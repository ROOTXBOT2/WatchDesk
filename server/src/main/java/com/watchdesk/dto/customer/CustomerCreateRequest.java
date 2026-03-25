package com.watchdesk.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomerCreateRequest {
    @NotBlank(message = "이름은 필수입니다")
    @Size(max = 50)
    private String name;

    private String gender; // M, F, unknown

    private String features;

    @NotBlank(message = "등록 사유는 필수입니다")
    private String reason;

    private String grade; // defaults to "blacklist"
}
