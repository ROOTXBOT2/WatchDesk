package com.watchdesk.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCreateRequest {
    @NotBlank(message = "사용자명은 필수입니다")
    @Size(max = 50)
    private String username;

    @NotBlank(message = "비밀번호는 필수입니다")
    @Size(min = 6, message = "비밀번호는 6자 이상이어야 합니다")
    private String password;

    @Size(max = 50)
    private String displayName;

    @NotNull(message = "소속 지점은 필수입니다")
    private Long branchId;

    @NotBlank(message = "역할은 필수입니다")
    private String role; // admin, staff

    private String permission; // read_only, read_write (default: read_write)
}
