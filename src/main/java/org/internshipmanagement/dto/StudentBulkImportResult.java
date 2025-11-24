package org.internshipmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of bulk student import operation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentBulkImportResult {
    private int totalRows;
    private int successCount;
    private int failureCount;
    private List<StudentImportDTO> successfulStudents = new ArrayList<>();
    private List<StudentImportDTO> failedStudents = new ArrayList<>();
    
    public void addSuccess(StudentImportDTO student) {
        successfulStudents.add(student);
        successCount++;
    }
    
    public void addFailure(StudentImportDTO student) {
        failedStudents.add(student);
        failureCount++;
    }
    
    public boolean hasErrors() {
        return failureCount > 0;
    }
}
