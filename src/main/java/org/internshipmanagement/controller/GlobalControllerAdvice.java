package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.Notification;
import org.internshipmanagement.model.User;
import org.internshipmanagement.service.NotificationService;
import org.internshipmanagement.service.UserService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * Global controller advice to add common model attributes to all views
 */
@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalControllerAdvice {
    
    private final NotificationService notificationService;
    private final UserService userService;
    
    /**
     * Add unread notification count to all views
     */
    @ModelAttribute("unreadCount")
    public long getUnreadNotificationCount() {
        try {
            return userService.getCurrentUser()
                .map(notificationService::countUnreadNotifications)
                .orElse(0L);
        } catch (Exception e) {
            log.debug("Could not get unread notification count: {}", e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Add recent notifications to all views (for notification bell)
     */
    @ModelAttribute("notifications")
    public List<Notification> getRecentNotifications() {
        try {
            return userService.getCurrentUser()
                .map(notificationService::getRecentUnreadNotifications)
                .orElse(List.of());
        } catch (Exception e) {
            log.debug("Could not get recent notifications: {}", e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Add current user to all views
     */
    @ModelAttribute("currentUser")
    public User getCurrentUser() {
        return userService.getCurrentUser().orElse(null);
    }
}
