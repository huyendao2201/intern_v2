package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.internshipmanagement.dto.StudentBulkImportResult;
import org.internshipmanagement.dto.StudentImportDTO;
import org.internshipmanagement.model.Student;
import org.internshipmanagement.model.StudentClass;
import org.internshipmanagement.model.User;
import org.internshipmanagement.repository.StudentClassRepository;
import org.internshipmanagement.repository.StudentRepository;
import org.internshipmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentImportService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentClassRepository classRepository;

    /**
     * Import students from Excel file
     */
    public StudentBulkImportResult importFromExcel(MultipartFile file) throws IOException {
        return importFromExcelForClass(file, null, null);
    }

    /**
     * Import students from Excel file for a specific class
     */
    public StudentBulkImportResult importFromExcelForClass(MultipartFile file, Long classId, String classCode) throws IOException {
        StudentBulkImportResult result = new StudentBulkImportResult();
        List<StudentImportDTO> students = parseExcelFile(file);
        result.setTotalRows(students.size());

        for (StudentImportDTO dto : students) {
            try {
                // Auto-set class info if importing for specific class
                if (classId != null && classCode != null) {
                    dto.setClassName(classCode);
                }
                
                // Validate
                validateStudent(dto);
                
                if (!dto.isValid()) {
                    result.addFailure(dto);
                    continue;
                }

                // Create or update student in separate transaction
                Student student = importSingleStudent(dto);
                
                // Assign to class if classId provided
                if (classId != null && student != null) {
                    assignStudentToClass(student.getStudentCode(), classId);
                }
                
                result.addSuccess(dto);
                
            } catch (Exception e) {
                log.error("Error importing student at row {}: {}", dto.getRowNumber(), e.getMessage());
                dto.setErrorMessage(e.getMessage());
                result.addFailure(dto);
            }
        }

        log.info("Import completed: {} success, {} failed out of {} total", 
            result.getSuccessCount(), result.getFailureCount(), result.getTotalRows());
        
        return result;
    }

    /**
     * Parse Excel file and extract student data
     */
    private List<StudentImportDTO> parseExcelFile(MultipartFile file) throws IOException {
        List<StudentImportDTO> students = new ArrayList<>();
        
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            int rowNumber = 0;
            
            for (Row row : sheet) {
                rowNumber++;
                
                // Skip header row
                if (rowNumber == 1) {
                    continue;
                }
                
                // Skip empty rows
                if (isRowEmpty(row)) {
                    continue;
                }
                
                StudentImportDTO dto = new StudentImportDTO();
                dto.setRowNumber(rowNumber);
                
                try {
                    // Column 0: Student Code (Mã SV)
                    dto.setStudentCode(getCellValueAsString(row.getCell(0)));
                    
                    // Column 1: Full Name (Họ và tên)
                    dto.setFullName(getCellValueAsString(row.getCell(1)));
                    
                    // Column 2: Email
                    dto.setEmail(getCellValueAsString(row.getCell(2)));
                    
                    // Column 3: Class (Lớp)
                    dto.setClassName(getCellValueAsString(row.getCell(3)));
                    
                    // Column 4: Phone (Số điện thoại)
                    dto.setPhone(getCellValueAsString(row.getCell(4)));
                    
                    // Column 5: Address (Địa chỉ)
                    dto.setAddress(getCellValueAsString(row.getCell(5)));
                    
                    students.add(dto);
                    
                } catch (Exception e) {
                    log.error("Error parsing row {}: {}", rowNumber, e.getMessage());
                    dto.setErrorMessage("Lỗi đọc dữ liệu: " + e.getMessage());
                    students.add(dto);
                }
            }
        }
        
        log.info("Parsed {} students from Excel file", students.size());
        return students;
    }

    /**
     * Get cell value as string
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    // Convert number to string without decimal point for student codes
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (long) numericValue) {
                        return String.valueOf((long) numericValue);
                    }
                    return String.valueOf(numericValue);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

    /**
     * Check if row is empty
     */
    private boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }
        
        for (int i = 0; i < 6; i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellValueAsString(cell);
                if (value != null && !value.trim().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Validate student data
     */
    private void validateStudent(StudentImportDTO dto) {
        StringBuilder errors = new StringBuilder();
        
        if (dto.getStudentCode() == null || dto.getStudentCode().trim().isEmpty()) {
            errors.append("Mã sinh viên không được để trống. ");
        }
        
        if (dto.getFullName() == null || dto.getFullName().trim().isEmpty()) {
            errors.append("Họ tên không được để trống. ");
        }
        
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            errors.append("Email không được để trống. ");
        } else if (!dto.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errors.append("Email không hợp lệ. ");
        }
        
        if (dto.getClassName() == null || dto.getClassName().trim().isEmpty()) {
            errors.append("Lớp không được để trống. ");
        }
        
        if (errors.length() > 0) {
            dto.setErrorMessage(errors.toString().trim());
        }
    }

    /**
     * Import single student in separate transaction
     */
    @Transactional
    public Student importSingleStudent(StudentImportDTO dto) {
        return createOrUpdateStudent(dto);
    }

    /**
     * Create or update student in database
     */
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public Student createOrUpdateStudent(StudentImportDTO dto) {
        // First, check if student exists by student code
        Student existingStudent = studentRepository.findByStudentCode(dto.getStudentCode())
            .orElse(null);
        
        if (existingStudent != null) {
            // Student exists - update information
            User user = existingStudent.getUser();
            
            // Update user information
            user.setName(dto.getFullName());
            user.setEmail(dto.getEmail());
            userRepository.save(user);
            
            // Update student information
            existingStudent.setClassName(dto.getClassName());
            existingStudent.setPhone(dto.getPhone());
            existingStudent.setAddress(dto.getAddress());
            
            log.info("Updated existing student: {}", dto.getStudentCode());
            return studentRepository.save(existingStudent);
        }
        
        // Student doesn't exist - create new
        // Check if user exists by email
        User user = userRepository.findByEmail(dto.getEmail())
            .orElseGet(() -> {
                // Create new user
                User newUser = new User();
                newUser.setEmail(dto.getEmail());
                newUser.setName(dto.getFullName());
                newUser.setRole(User.Role.STUDENT);
                return userRepository.save(newUser);
            });
        
        // Update user name if different
        if (!user.getName().equals(dto.getFullName())) {
            user.setName(dto.getFullName());
            userRepository.save(user);
        }
        
        // Check if student exists by user (in case email exists but different student code)
        Student student = studentRepository.findByUser(user)
            .orElseGet(() -> {
                // Create new student
                Student newStudent = new Student();
                newStudent.setUser(user);
                return newStudent;
            });
        
        // Update student information
        student.setStudentCode(dto.getStudentCode());
        student.setClassName(dto.getClassName());
        student.setPhone(dto.getPhone());
        student.setAddress(dto.getAddress());
        
        log.info("Created new student: {}", dto.getStudentCode());
        return studentRepository.save(student);
    }

    /**
     * Add single student manually
     */
    @Transactional
    public Student addStudent(StudentImportDTO dto) {
        validateStudent(dto);
        
        if (!dto.isValid()) {
            throw new RuntimeException(dto.getErrorMessage());
        }
        
        // Check if student code already exists
        if (studentRepository.findByStudentCode(dto.getStudentCode()).isPresent()) {
            throw new RuntimeException("Mã sinh viên đã tồn tại: " + dto.getStudentCode());
        }
        
        // Check if email already exists
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Email đã tồn tại: " + dto.getEmail());
        }
        
        return createOrUpdateStudent(dto);
    }

    /**
     * Update existing student
     */
    @Transactional
    public Student updateStudent(Long studentId, StudentImportDTO dto) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));
        
        validateStudent(dto);
        
        if (!dto.isValid()) {
            throw new RuntimeException(dto.getErrorMessage());
        }
        
        // Check if student code is changed and already exists
        if (!student.getStudentCode().equals(dto.getStudentCode())) {
            if (studentRepository.findByStudentCode(dto.getStudentCode()).isPresent()) {
                throw new RuntimeException("Mã sinh viên đã tồn tại: " + dto.getStudentCode());
            }
        }
        
        // Update user information
        User user = student.getUser();
        user.setName(dto.getFullName());
        user.setEmail(dto.getEmail());
        userRepository.save(user);
        
        // Update student information
        student.setStudentCode(dto.getStudentCode());
        student.setClassName(dto.getClassName());
        student.setPhone(dto.getPhone());
        student.setAddress(dto.getAddress());
        
        return studentRepository.save(student);
    }

    /**
     * Generate Excel template for student import
     */
    public byte[] generateExcelTemplate() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Danh sách sinh viên");
            
            // Create header row with styling
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            // Define headers
            String[] headers = {
                "Mã sinh viên", 
                "Họ và tên", 
                "Email", 
                "Lớp", 
                "Số điện thoại", 
                "Địa chỉ"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256); // Set column width
            }
            
            // Add sample data row
            Row sampleRow = sheet.createRow(1);
            sampleRow.createCell(0).setCellValue("1150080097");
            sampleRow.createCell(1).setCellValue("Nguyễn Văn A");
            sampleRow.createCell(2).setCellValue("1150080097@sv.hcmunre.edu.vn");
            sampleRow.createCell(3).setCellValue("DHKTPM17A");
            sampleRow.createCell(4).setCellValue("0901234567");
            sampleRow.createCell(5).setCellValue("TP. Hồ Chí Minh");
            
            // Write to byte array
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * Assign student to a class
     */
    @Transactional
    public void assignStudentToClass(String studentCode, Long classId) {
        Student student = studentRepository.findByStudentCode(studentCode)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên: " + studentCode));
        
        StudentClass studentClass = classRepository.findById(classId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
        
        student.setStudentClass(studentClass);
        student.setClassName(studentClass.getClassCode()); // Keep backward compatibility
        studentRepository.save(student);
        
        log.info("Assigned student {} to class {}", studentCode, studentClass.getClassCode());
    }

    /**
     * Remove student from class
     */
    @Transactional
    public void removeStudentFromClass(String studentCode) {
        Student student = studentRepository.findByStudentCode(studentCode)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên: " + studentCode));
        
        student.setStudentClass(null);
        studentRepository.save(student);
        
        log.info("Removed student {} from class", studentCode);
    }
}
