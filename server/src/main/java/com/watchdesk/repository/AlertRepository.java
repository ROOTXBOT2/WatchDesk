package com.watchdesk.repository;

import com.watchdesk.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    Page<Alert> findByBranchId(Long branchId, Pageable pageable);
    Page<Alert> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);

    @Query("SELECT a.branch.id, COUNT(a) FROM Alert a WHERE a.createdAt >= :since GROUP BY a.branch.id")
    List<Object[]> countByBranchSince(@Param("since") LocalDateTime since);
}
