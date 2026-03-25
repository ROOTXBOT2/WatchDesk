package com.watchdesk.service;

import com.watchdesk.dto.user.UserCreateRequest;
import com.watchdesk.dto.user.UserResponse;
import com.watchdesk.entity.Branch;
import com.watchdesk.entity.User;
import com.watchdesk.exception.ResourceNotFoundException;
import com.watchdesk.repository.BranchRepository;
import com.watchdesk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    public List<UserResponse> getByBranch(Long branchId) {
        return userRepository.findByBranchId(branchId).stream().map(UserResponse::from).toList();
    }

    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다: " + id));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse create(UserCreateRequest request, Long adminUserId) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("이미 존재하는 사용자명입니다: " + request.getUsername());
        }

        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("지점을 찾을 수 없습니다: " + request.getBranchId()));

        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .displayName(request.getDisplayName())
                .branch(branch)
                .role(request.getRole())
                .permission(request.getPermission() != null ? request.getPermission() : "read_write")
                .build();

        user = userRepository.save(user);

        activityLogService.log(adminUserId, "CREATE", "user", user.getId(),
                Map.of("username", user.getUsername(), "role", user.getRole()));

        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse update(Long id, UserCreateRequest request, Long adminUserId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다: " + id));

        if (request.getDisplayName() != null) user.setDisplayName(request.getDisplayName());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getBranchId() != null) {
            Branch branch = branchRepository.findById(request.getBranchId())
                    .orElseThrow(() -> new ResourceNotFoundException("지점을 찾을 수 없습니다: " + request.getBranchId()));
            user.setBranch(branch);
        }
        if (request.getRole() != null) user.setRole(request.getRole());
        if (request.getPermission() != null) user.setPermission(request.getPermission());

        user = userRepository.save(user);

        activityLogService.log(adminUserId, "UPDATE", "user", user.getId(),
                Map.of("username", user.getUsername()));

        return UserResponse.from(user);
    }

    @Transactional
    public void deactivate(Long id, Long adminUserId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다: " + id));

        user.setIsActive(false);
        userRepository.save(user);

        activityLogService.log(adminUserId, "DEACTIVATE", "user", user.getId(),
                Map.of("username", user.getUsername()));
    }
}
