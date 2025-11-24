package org.internshipmanagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity for in-app notifications
 */
@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notification_user", columnList = "user_id"),
    @Index(name = "idx_notification_read", columnList = "is_read"),
    @Index(name = "idx_notification_created", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Người nhận thông báo
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationType type; // Loại thông báo
    
    @Column(nullable = false, length = 255)
    private String title; // Tiêu đề
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message; // Nội dung
    
    @Column(name = "link_url", length = 500)
    private String linkUrl; // Link đến trang liên quan
    
    @Column(name = "entity_type", length = 50)
    private String entityType; // Loại đối tượng liên quan
    
    @Column(name = "entity_id")
    private Long entityId; // ID đối tượng liên quan
    
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false; // Đã đọc chưa
    
    @Column(name = "read_at")
    private LocalDateTime readAt; // Thời gian đọc
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority = Priority.NORMAL; // Độ ưu tiên
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt; // Thời gian hết hạn (optional)
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (isRead == null) {
            isRead = false;
        }
        if (priority == null) {
            priority = Priority.NORMAL;
        }
    }
    
    /**
     * Mark notification as read
     */
    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }
    
    /**
     * Check if notification is expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * Notification types
     */
    public enum NotificationType {
        // Registration notifications
        REGISTRATION_APPROVED("Đơn đăng ký được duyệt", "success"),
        REGISTRATION_REJECTED("Đơn đăng ký bị từ chối", "error"),
        REGISTRATION_PENDING("Đơn đăng ký mới", "info"),
        
        // Report notifications
        REPORT_DEADLINE_SOON("Sắp đến hạn nộp báo cáo", "warning"),
        REPORT_SCORED("Báo cáo đã được chấm điểm", "success"),
        REPORT_SUBMITTED("Báo cáo mới được nộp", "info"),
        
        // Evaluation notifications
        EVALUATION_RECEIVED("Nhận được đánh giá mới", "success"),
        
        // Assignment notifications
        STUDENT_ASSIGNED("Sinh viên mới được phân công", "info"),
        LECTURER_ASSIGNED("Giảng viên được phân công", "info"),
        
        // Company notifications
        COMPANY_APPROVED("Công ty được phê duyệt", "success"),
        COMPANY_REJECTED("Công ty bị từ chối", "error"),
        COMPANY_PENDING("Công ty mới đăng ký", "info"),
        
        // Period notifications
        PERIOD_CREATED("Đợt thực tập mới", "info"),
        PERIOD_UPDATED("Đợt thực tập cập nhật", "info"),
        
        // System notifications
        SYSTEM_ANNOUNCEMENT("Thông báo hệ thống", "info"),
        SYSTEM_MAINTENANCE("Bảo trì hệ thống", "warning"),
        
        // Other
        OTHER("Thông báo khác", "info");
        
        private final String displayName;
        private final String badgeColor;
        
        NotificationType(String displayName, String badgeColor) {
            this.displayName = displayName;
            this.badgeColor = badgeColor;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public String getBadgeColor() {
            return badgeColor;
        }
    }
    
    /**
     * Priority levels
     */
    public enum Priority {
        LOW,
        NORMAL,
        HIGH,
        URGENT
    }
}
