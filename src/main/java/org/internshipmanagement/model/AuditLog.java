package org.internshipmanagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity for tracking all important actions in the system
 */
@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_user", columnList = "user_id"),
    @Index(name = "idx_audit_action", columnList = "action"),
    @Index(name = "idx_audit_entity", columnList = "entity_type,entity_id"),
    @Index(name = "idx_audit_timestamp", columnList = "timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Người thực hiện hành động
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Action action; // Loại hành động
    
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType; // Loại đối tượng (Student, Company, Report, etc.)
    
    @Column(name = "entity_id")
    private Long entityId; // ID của đối tượng
    
    @Column(name = "entity_name", length = 255)
    private String entityName; // Tên đối tượng (để dễ đọc)
    
    @Column(columnDefinition = "TEXT")
    private String description; // Mô tả chi tiết
    
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue; // Giá trị cũ (JSON format)
    
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue; // Giá trị mới (JSON format)
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress; // IP address của người thực hiện
    
    @Column(name = "user_agent", length = 500)
    private String userAgent; // Browser/Device info
    
    @Column(nullable = false)
    private LocalDateTime timestamp; // Thời gian thực hiện
    
    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
    
    /**
     * Các loại hành động có thể audit
     */
    public enum Action {
        // Registration actions
        REGISTRATION_CREATED,
        REGISTRATION_APPROVED,
        REGISTRATION_REJECTED,
        
        // Report actions
        REPORT_SUBMITTED,
        REPORT_SCORED_BY_COMPANY,
        REPORT_SCORED_BY_LECTURER,
        REPORT_APPROVED,
        REPORT_REJECTED,
        
        // Evaluation actions
        EVALUATION_CREATED,
        EVALUATION_UPDATED,
        
        // Student actions
        STUDENT_CREATED,
        STUDENT_UPDATED,
        STUDENT_DELETED,
        STUDENT_ASSIGNED_LECTURER,
        
        // Company actions
        COMPANY_CREATED,
        COMPANY_APPROVED,
        COMPANY_REJECTED,
        COMPANY_UPDATED,
        
        // Period actions
        PERIOD_CREATED,
        PERIOD_UPDATED,
        PERIOD_ACTIVATED,
        PERIOD_DEACTIVATED,
        
        // Lecturer actions
        LECTURER_CREATED,
        LECTURER_UPDATED,
        LECTURER_ASSIGNED,
        
        // User actions
        USER_LOGIN,
        USER_LOGOUT,
        USER_PROFILE_UPDATED,
        
        // Admin actions
        BULK_IMPORT_STUDENTS,
        EXPORT_REPORT,
        
        // Other
        OTHER
    }
}
