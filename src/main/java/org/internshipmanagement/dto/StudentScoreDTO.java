package org.internshipmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentScoreDTO {
    private Long studentId;
    private String studentCode;
    private String fullName;
    private String className;
    private String companyName;
    private String periodName;
    private Double lecturerScore;
    private Double companyScore;
    private Double averageScore;
    private String grade;
    
    public void calculateAverageAndGrade() {
        // Calculate average
        if (lecturerScore != null && companyScore != null) {
            averageScore = (lecturerScore + companyScore) / 2.0;
        } else if (lecturerScore != null) {
            averageScore = lecturerScore;
        } else if (companyScore != null) {
            averageScore = companyScore;
        }
        
        // Calculate grade
        if (averageScore != null) {
            if (averageScore >= 9.0) {
                grade = "Xuất sắc";
            } else if (averageScore >= 8.0) {
                grade = "Giỏi";
            } else if (averageScore >= 7.0) {
                grade = "Khá";
            } else if (averageScore >= 5.0) {
                grade = "Trung bình";
            } else {
                grade = "Yếu";
            }
        }
    }
}
