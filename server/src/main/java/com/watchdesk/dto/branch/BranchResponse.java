package com.watchdesk.dto.branch;

import com.watchdesk.entity.Branch;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class BranchResponse {
    private Long id;
    private String name;
    private String address;
    private Boolean isActive;
    private LocalDateTime createdAt;

    public static BranchResponse from(Branch b) {
        return BranchResponse.builder()
                .id(b.getId())
                .name(b.getName())
                .address(b.getAddress())
                .isActive(b.getIsActive())
                .createdAt(b.getCreatedAt())
                .build();
    }
}
