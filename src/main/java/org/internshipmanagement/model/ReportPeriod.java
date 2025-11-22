package org.internshipmanagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "report_periods")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportPeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "period_id", nullable = false)
    private InternshipPeriod period;

    @Column(nullable = false)
    private String name;

    @Column(name = "sequence_number", nullable = false)
    private Integer sequenceNumber; // Thứ tự đợt báo cáo (1, 2, 3...)

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false)
    private Report.ReportType reportType;

    @Column(name = "submission_start", nullable = false)
    private LocalDate submissionStart;

    @Column(name = "submission_end", nullable = false)
    private LocalDate submissionEnd;

    private String description;

    @ManyToOne
    @JoinColumn(name = "lecturer_id")
    private Lecturer lecturer; // Người tạo (nếu là giảng viên)

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company; // Người tạo (nếu là doanh nghiệp)

    @Column(nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "reportPeriod", cascade = CascadeType.ALL)
    private List<Report> reports = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

