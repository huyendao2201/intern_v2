package org.internshipmanagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity for student-proposed companies (companies not in the system)
 */
@Entity
@Table(name = "student_company_proposals")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentCompanyProposal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "period_id", nullable = false)
    private InternshipPeriod period;
    
    // Company Information
    @Column(nullable = false)
    private String companyName;
    
    @Column(nullable = false)
    private String companyAddress;
    
    @Column(nullable = false)
    private String companyPhone;
    
    @Column(nullable = false)
    private String companyEmail;
    
    private String companyWebsite;
    
    @Column(length = 1000)
    private String companyDescription;
    
    private String industry;
    
    private Integer companySize; // Number of employees
    
    // Contact Person
    @Column(nullable = false)
    private String contactPersonName;
    
    @Column(nullable = false)
    private String contactPersonPosition;
    
    @Column(nullable = false)
    private String contactPersonPhone;
    
    @Column(nullable = false)
    private String contactPersonEmail;
    
    // Internship Details
    @Column(nullable = false)
    private String internshipPosition;
    
    @Column(length = 2000)
    private String internshipDescription;
    
    @Column(length = 1000)
    private String internshipRequirements;
    
    private String workingHours;
    
    private String benefits;
    
    // Supporting Documents
    private String acceptanceLetterPath; // Path to uploaded acceptance letter
    
    private String additionalDocumentPath; // Path to additional documents
    
    // Approval Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus status = ApprovalStatus.PENDING;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy; // Lecturer or Admin who approved
    
    @Column(length = 1000)
    private String rejectionReason;
    
    @Column(nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();
    
    private LocalDateTime reviewedAt;
    
    // If approved, link to created company and registration
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_company_id")
    private Company createdCompany;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registration_id")
    private InternshipRegistration registration;
    
    public enum ApprovalStatus {
        PENDING("Chờ duyệt", "warning"),
        APPROVED("Đã duyệt", "success"),
        REJECTED("Bị từ chối", "danger"),
        UNDER_REVIEW("Đang xem xét", "info");
        
        private final String displayName;
        private final String badgeColor;
        
        ApprovalStatus(String displayName, String badgeColor) {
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
}
