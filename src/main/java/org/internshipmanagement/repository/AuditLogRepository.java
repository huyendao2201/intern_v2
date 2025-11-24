package org.internshipmanagement.repository;

import org.internshipmanagement.model.AuditLog;
import org.internshipmanagement.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    /**
     * Find audit logs by user
     */
    Page<AuditLog> findByUserOrderByTimestampDesc(User user, Pageable pageable);
    
    /**
     * Find audit logs by action
     */
    Page<AuditLog> findByActionOrderByTimestampDesc(AuditLog.Action action, Pageable pageable);
    
    /**
     * Find audit logs by entity
     */
    Page<AuditLog> findByEntityTypeAndEntityIdOrderByTimestampDesc(
        String entityType, Long entityId, Pageable pageable);
    
    /**
     * Find audit logs within date range
     */
    Page<AuditLog> findByTimestampBetweenOrderByTimestampDesc(
        LocalDateTime start, LocalDateTime end, Pageable pageable);
    
    /**
     * Find recent audit logs
     */
    List<AuditLog> findTop50ByOrderByTimestampDesc();
    
    /**
     * Search audit logs with filters
     */
    @Query("SELECT a FROM AuditLog a WHERE " +
           "(:userId IS NULL OR a.user.id = :userId) " +
           "AND (:action IS NULL OR a.action = :action) " +
           "AND (:entityType IS NULL OR a.entityType = :entityType) " +
           "AND (:entityId IS NULL OR a.entityId = :entityId) " +
           "AND (:startDate IS NULL OR a.timestamp >= :startDate) " +
           "AND (:endDate IS NULL OR a.timestamp <= :endDate) " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(a.entityName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(a.user.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> searchAuditLogs(
        @Param("userId") Long userId,
        @Param("action") AuditLog.Action action,
        @Param("entityType") String entityType,
        @Param("entityId") Long entityId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("keyword") String keyword,
        Pageable pageable
    );
    
    /**
     * Count audit logs by action
     */
    long countByAction(AuditLog.Action action);
    
    /**
     * Count audit logs by user
     */
    long countByUser(User user);
    
    /**
     * Get audit logs for specific entity with history
     */
    @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType AND a.entityId = :entityId " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> getEntityHistory(@Param("entityType") String entityType, @Param("entityId") Long entityId);
}
