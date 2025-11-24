package org.internshipmanagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "registration_id", nullable = false)
    private InternshipRegistration registration;

    @ManyToOne
    @JoinColumn(name = "report_period_id")
    private ReportPeriod reportPeriod; // Đợt báo cáo được chọn

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false)
    private ReportType reportType;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "file_name")
    private String fileName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status = ReportStatus.SUBMITTED;

    @Deprecated
    private Double score; // Giữ lại để tương thích, nhưng nên dùng companyScore và lecturerScore

    @Column(name = "company_score")
    private Double companyScore; // Điểm của công ty

    @Column(name = "lecturer_score")
    private Double lecturerScore; // Điểm của giảng viên

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt; // Thời gian nộp báo cáo
    
    @Column(name = "scored")
    private Boolean scored = false; // Đã chấm điểm chưa

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (submittedAt == null) {
            submittedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ReportType {
        WEEKLY, FINAL, CONFIRMATION_LETTER
    }

    public enum ReportStatus {
        SUBMITTED, REVIEWED, APPROVED, REJECTED
    }
}

