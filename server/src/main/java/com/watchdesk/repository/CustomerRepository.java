package com.watchdesk.repository;

import com.watchdesk.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Page<Customer> findByIsActiveTrue(Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.isActive = true " +
           "AND (LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.features) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.reason) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Customer> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.isActive = true AND c.branch.id = :branchId")
    Page<Customer> findByBranchId(@Param("branchId") Long branchId, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.isActive = true AND c.grade = :grade")
    Page<Customer> findByGrade(@Param("grade") String grade, Pageable pageable);

    // Sync: get customers updated after a given timestamp
    @Query("SELECT c FROM Customer c WHERE c.updatedAt > :since")
    List<Customer> findUpdatedSince(@Param("since") LocalDateTime since);

    // Stats: count by branch
    @Query("SELECT c.branch.id, COUNT(c) FROM Customer c WHERE c.isActive = true GROUP BY c.branch.id")
    List<Object[]> countByBranch();

    // Stats: count by month
    @Query("SELECT FUNCTION('date_trunc', 'month', c.createdAt), COUNT(c) FROM Customer c " +
           "WHERE c.createdAt >= :since GROUP BY FUNCTION('date_trunc', 'month', c.createdAt) " +
           "ORDER BY FUNCTION('date_trunc', 'month', c.createdAt)")
    List<Object[]> countByMonth(@Param("since") LocalDateTime since);
}
