package org.internshipmanagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing a student class (Lớp học)
 */
@Entity
@Table(name = "student_classes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentClass {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "class_code", unique = true, nullable = false)
    private String classCode; // Mã lớp: VD: DHKTPM17A
    
    @Column(name = "class_name", nullable = false)
    private String className; // Tên lớp: VD: Lớp Kỹ thuật phần mềm K17A
    
    @Column(name = "academic_year")
    private String academicYear; // Năm học: VD: 2017-2021
    
    @Column(name = "major")
    private String major; // Ngành: VD: Kỹ thuật phần mềm
    
    @Column(name = "department")
    private String department; // Khoa: VD: Công nghệ thông tin
    
    @Column(name = "total_students")
    private Integer totalStudents = 0; // Tổng số sinh viên
    
    @Column(name = "description", length = 1000)
    private String description; // Mô tả
    
    @Column(name = "is_active")
    private Boolean isActive = true; // Trạng thái hoạt động
    
    @ManyToOne
    @JoinColumn(name = "lecturer_id")
    private Lecturer classAdvisor; // Giảng viên chủ nhiệm
    
    @OneToMany(mappedBy = "studentClass", cascade = CascadeType.ALL)
    private List<Student> students; // Danh sách sinh viên
    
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
    
    /**
     * Update total students count
     */
    public void updateTotalStudents() {
        if (students != null) {
            this.totalStudents = students.size();
        }
    }
}
