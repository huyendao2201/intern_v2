package org.internshipmanagement.repository;

import org.internshipmanagement.model.Notification;
import org.internshipmanagement.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    /**
     * Find all notifications for a user
     */
    Page<Notification> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    /**
     * Find unread notifications for a user
     */
    Page<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(User user, Pageable pageable);
    
    /**
     * Find unread notifications list (for bell icon)
     */
    List<Notification> findTop10ByUserAndIsReadFalseOrderByCreatedAtDesc(User user);
    
    /**
     * Count unread notifications
     */
    long countByUserAndIsReadFalse(User user);
    
    /**
     * Find notifications by type
     */
    Page<Notification> findByUserAndTypeOrderByCreatedAtDesc(
        User user, Notification.NotificationType type, Pageable pageable);
    
    /**
     * Find notifications by priority
     */
    Page<Notification> findByUserAndPriorityOrderByCreatedAtDesc(
        User user, Notification.Priority priority, Pageable pageable);
    
    /**
     * Find notifications within date range
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user " +
           "AND n.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findByUserAndDateRange(
        @Param("user") User user,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );
    
    /**
     * Mark all notifications as read for a user
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt " +
           "WHERE n.user = :user AND n.isRead = false")
    int markAllAsRead(@Param("user") User user, @Param("readAt") LocalDateTime readAt);
    
    /**
     * Mark notification as read
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt " +
           "WHERE n.id = :id")
    int markAsRead(@Param("id") Long id, @Param("readAt") LocalDateTime readAt);
    
    /**
     * Delete old read notifications
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.isRead = true " +
           "AND n.readAt < :cutoffDate")
    int deleteOldReadNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * Delete expired notifications
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.expiresAt IS NOT NULL " +
           "AND n.expiresAt < :now")
    int deleteExpiredNotifications(@Param("now") LocalDateTime now);
    
    /**
     * Get high priority unread notifications
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user " +
           "AND n.isRead = false " +
           "AND n.priority IN ('HIGH', 'URGENT') " +
           "ORDER BY n.priority DESC, n.createdAt DESC")
    List<Notification> getHighPriorityNotifications(@Param("user") User user);
}
