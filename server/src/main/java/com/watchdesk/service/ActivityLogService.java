package com.watchdesk.service;

import com.watchdesk.entity.ActivityLog;
import com.watchdesk.entity.Branch;
import com.watchdesk.entity.User;
import com.watchdesk.repository.ActivityLogRepository;
import com.watchdesk.repository.BranchRepository;
import com.watchdesk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;

    public void log(Long userId, String action, String targetType, Long targetId, Map<String, Object> details) {
        User user = userId != null ? userRepository.findById(userId).orElse(null) : null;
        Branch branch = user != null && user.getBranch() != null ? user.getBranch() : null;

        ActivityLog log = ActivityLog.builder()
                .user(user)
                .branch(branch)
                .action(action)
                .targetType(targetType)
                .targetId(targetId)
                .details(details)
                .build();
        activityLogRepository.save(log);
    }

    public Page<ActivityLog> getLogs(Pageable pageable) {
        return activityLogRepository.findAll(pageable);
    }

    public Page<ActivityLog> getLogsByDateRange(LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return activityLogRepository.findByCreatedAtBetween(from, to, pageable);
    }

    public Page<ActivityLog> getLogsByBranch(Long branchId, Pageable pageable) {
        return activityLogRepository.findByBranchId(branchId, pageable);
    }

    public Page<ActivityLog> getLogsByUser(Long userId, Pageable pageable) {
        return activityLogRepository.findByUserId(userId, pageable);
    }
}
