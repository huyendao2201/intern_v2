package org.internshipmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for importing student data (manual or from Excel)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentImportDTO {
    private String studentCode;  // Mã số sinh viên
    private String fullName;     // Họ và tên
    private String email;        // Email
    private String className;    // Lớp
    private String phone;        // Số điện thoại
    private String address;      // Địa chỉ
    
    // For validation
    private int rowNumber;       // Số dòng trong Excel (để báo lỗi)
    private String errorMessage; // Thông báo lỗi nếu có
    
    public boolean isValid() {
        return errorMessage == null || errorMessage.isEmpty();
    }
}
