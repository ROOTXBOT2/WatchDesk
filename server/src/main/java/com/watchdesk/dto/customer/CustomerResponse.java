package com.watchdesk.dto.customer;

import com.watchdesk.entity.Customer;
import com.watchdesk.entity.CustomerPhoto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class CustomerResponse {
    private Long id;
    private String name;
    private String gender;
    private String features;
    private String reason;
    private String grade;
    private Boolean isActive;
    private Long registeredById;
    private String registeredByName;
    private Long branchId;
    private String branchName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PhotoInfo> photos;

    @Data
    @Builder
    @AllArgsConstructor
    public static class PhotoInfo {
        private Long id;
        private String originalFilename;
        private Integer fileSize;
        private LocalDateTime createdAt;
    }

    public static CustomerResponse from(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .gender(c.getGender())
                .features(c.getFeatures())
                .reason(c.getReason())
                .grade(c.getGrade())
                .isActive(c.getIsActive())
                .registeredById(c.getRegisteredBy() != null ? c.getRegisteredBy().getId() : null)
                .registeredByName(c.getRegisteredBy() != null ? c.getRegisteredBy().getDisplayName() : null)
                .branchId(c.getBranch() != null ? c.getBranch().getId() : null)
                .branchName(c.getBranch() != null ? c.getBranch().getName() : null)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .photos(c.getPhotos() != null ? c.getPhotos().stream().map(CustomerResponse::toPhotoInfo).toList() : List.of())
                .build();
    }

    private static PhotoInfo toPhotoInfo(CustomerPhoto p) {
        return PhotoInfo.builder()
                .id(p.getId())
                .originalFilename(p.getOriginalFilename())
                .fileSize(p.getFileSize())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
