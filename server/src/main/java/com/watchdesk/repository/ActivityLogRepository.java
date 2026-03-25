package com.watchdesk.repository;

import com.watchdesk.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    Page<ActivityLog> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);
    Page<ActivityLog> findByBranchId(Long branchId, Pageable pageable);
    Page<ActivityLog> findByUserId(Long userId, Pageable pageable);
}
