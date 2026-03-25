package com.watchdesk.dto.branch;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BranchCreateRequest {
    @NotBlank(message = "지점명은 필수입니다")
    @Size(max = 100)
    private String name;

    @Size(max = 200)
    private String address;
}
