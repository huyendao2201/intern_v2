package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.Notification;
import org.internshipmanagement.model.User;
import org.internshipmanagement.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    /**
     * Create a notification asynchronously
     */
    @Async
    @Transactional
    public void createNotification(User user, Notification.NotificationType type,
                                   String title, String message, String linkUrl) {
        try {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setType(type);
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setLinkUrl(linkUrl);
            notification.setPriority(Notification.Priority.NORMAL);
            
            notificationRepository.save(notification);
            log.debug("Notification created for user {}: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error creating notification", e);
        }
    }
    
    /**
     * Create a notification with priority
     */
    @Async
    @Transactional
    public void createNotification(User user, Notification.NotificationType type,
                                   String title, String message, String linkUrl,
                                   Notification.Priority priority) {
        try {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setType(type);
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setLinkUrl(linkUrl);
            notification.setPriority(priority);
            
            notificationRepository.save(notification);
            log.debug("Notification created for user {} with priority {}: {}", 
                user.getEmail(), priority, title);
        } catch (Exception e) {
            log.error("Error creating notification", e);
        }
    }
    
    /**
     * Create notification with entity reference
     */
    @Async
    @Transactional
    public void createNotification(User user, Notification.NotificationType type,
                                   String title, String message, String linkUrl,
                                   String entityType, Long entityId,
                                   Notification.Priority priority) {
        try {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setType(type);
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setLinkUrl(linkUrl);
            notification.setEntityType(entityType);
            notification.setEntityId(entityId);
            notification.setPriority(priority);
            
            notificationRepository.save(notification);
            log.debug("Notification created for user {}: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error creating notification", e);
        }
    }
    
    /**
     * Get all notifications for current user
     */
    @Transactional(readOnly = true)
    public Page<Notification> getUserNotifications(User user, Pageable pageable) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }
    
    /**
     * Get unread notifications for current user
     */
    @Transactional(readOnly = true)
    public Page<Notification> getUnreadNotifications(User user, Pageable pageable) {
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user, pageable);
    }
    
    /**
     * Get recent unread notifications for bell icon
     */
    @Transactional(readOnly = true)
    public List<Notification> getRecentUnreadNotifications(User user) {
        return notificationRepository.findTop10ByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }
    
    /**
     * Count unread notifications
     */
    @Transactional(readOnly = true)
    public long countUnreadNotifications(User user) {
        return notificationRepository.countByUserAndIsReadFalse(user);
    }
    
    /**
     * Mark notification as read
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId, LocalDateTime.now());
    }
    
    /**
     * Mark all notifications as read
     */
    @Transactional
    public int markAllAsRead(User user) {
        return notificationRepository.markAllAsRead(user, LocalDateTime.now());
    }
    
    /**
     * Get high priority notifications
     */
    @Transactional(readOnly = true)
    public List<Notification> getHighPriorityNotifications(User user) {
        return notificationRepository.getHighPriorityNotifications(user);
    }
    
    /**
     * Delete notification
     */
    @Transactional
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }
    
    /**
     * Cleanup old read notifications (runs daily at 2 AM)
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupOldNotifications() {
        try {
            // Delete read notifications older than 30 days
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
            int deleted = notificationRepository.deleteOldReadNotifications(cutoffDate);
            log.info("Deleted {} old read notifications", deleted);
            
            // Delete expired notifications
            int expired = notificationRepository.deleteExpiredNotifications(LocalDateTime.now());
            log.info("Deleted {} expired notifications", expired);
        } catch (Exception e) {
            log.error("Error cleaning up notifications", e);
        }
    }
}
