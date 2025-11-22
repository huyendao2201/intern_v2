package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.EvaluationRepository;
import org.internshipmanagement.repository.InternshipRegistrationRepository;
import org.internshipmanagement.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportExportService {

    private final EvaluationRepository evaluationRepository;
    private final InternshipRegistrationRepository registrationRepository;
    private final ReportRepository reportRepository;

    /**
     * Xuất bảng điểm thực tập theo mẫu nhà trường
     */
    public byte[] exportScoreSheet(Long periodId, Long companyId) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Bảng điểm thực tập");

        // Create styles
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle titleStyle = createTitleStyle(workbook);
        CellStyle centerStyle = createCenterStyle(workbook);

        // Title
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("BẢNG ĐIỂM THỰC TẬP TỐT NGHIỆP");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

        // Get all approved registrations (not just evaluations)
        List<InternshipRegistration> registrations;
        if (periodId != null || companyId != null) {
            registrations = registrationRepository.findAll().stream()
                .filter(reg -> reg.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
                .filter(reg -> {
                    if (periodId != null && (reg.getPeriod() == null || 
                        !reg.getPeriod().getId().equals(periodId))) {
                        return false;
                    }
                    if (companyId != null && (reg.getCompany() == null ||
                        !reg.getCompany().getId().equals(companyId))) {
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());
        } else {
            registrations = registrationRepository.findAll().stream()
                .filter(reg -> reg.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
                .collect(Collectors.toList());
        }

        // Get all reports to calculate scores
        List<Report> allReports = reportRepository.findAll();
        Map<Student, List<Report>> studentReportsMap = allReports.stream()
            .filter(r -> r.getStudent() != null)
            .collect(Collectors.groupingBy(Report::getStudent));

        // Group registrations by student
        Map<Student, List<InternshipRegistration>> studentRegistrations = registrations.stream()
            .collect(Collectors.groupingBy(InternshipRegistration::getStudent));

        // Header row
        int rowNum = 2;
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"STT", "Mã SV", "Họ và tên", "Lớp", "Công ty thực tập", 
                           "Đợt thực tập", "Điểm giảng viên", "Điểm công ty", "Điểm TB", "Xếp loại"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data rows - iterate through all students with approved registrations
        int stt = 1;
        for (Map.Entry<Student, List<InternshipRegistration>> entry : studentRegistrations.entrySet()) {
            Student student = entry.getKey();
            List<InternshipRegistration> regs = entry.getValue();
            InternshipRegistration reg = regs.get(0); // Get first registration

            // Get reports for this student and calculate average scores
            List<Report> studentReports = studentReportsMap.getOrDefault(student, List.of());
            
            Double lecturerScore = null;
            Double companyScore = null;
            
            if (!studentReports.isEmpty()) {
                // Calculate average lecturer score
                List<Double> lecturerScores = studentReports.stream()
                    .map(Report::getLecturerScore)
                    .filter(score -> score != null)
                    .collect(Collectors.toList());
                
                if (!lecturerScores.isEmpty()) {
                    lecturerScore = lecturerScores.stream()
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);
                }
                
                // Calculate average company score
                List<Double> companyScores = studentReports.stream()
                    .map(Report::getCompanyScore)
                    .filter(score -> score != null)
                    .collect(Collectors.toList());
                
                if (!companyScores.isEmpty()) {
                    companyScore = companyScores.stream()
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);
                }
            }
            Double averageScore = null;
            if (lecturerScore != null && companyScore != null) {
                averageScore = (lecturerScore + companyScore) / 2.0;
            } else if (lecturerScore != null) {
                averageScore = lecturerScore;
            } else if (companyScore != null) {
                averageScore = companyScore;
            }

            String grade = getGrade(averageScore);

            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(stt++);
            row.createCell(1).setCellValue(student.getStudentCode() != null ? student.getStudentCode() : "");
            row.createCell(2).setCellValue(student.getUser() != null && student.getUser().getFullName() != null 
                ? student.getUser().getFullName() : "");
            row.createCell(3).setCellValue(student.getClassName() != null ? student.getClassName() : "");
            
            row.createCell(4).setCellValue(reg != null && reg.getCompany() != null 
                ? reg.getCompany().getName() : "");
            row.createCell(5).setCellValue(reg != null && reg.getPeriod() != null 
                ? reg.getPeriod().getName() : "");
            
            Cell lecturerCell = row.createCell(6);
            lecturerCell.setCellStyle(centerStyle);
            if (lecturerScore != null) {
                lecturerCell.setCellValue(lecturerScore);
            } else {
                lecturerCell.setCellValue("-");
            }

            Cell companyCell = row.createCell(7);
            companyCell.setCellStyle(centerStyle);
            if (companyScore != null) {
                companyCell.setCellValue(companyScore);
            } else {
                companyCell.setCellValue("-");
            }

            Cell avgCell = row.createCell(8);
            avgCell.setCellStyle(centerStyle);
            if (averageScore != null) {
                avgCell.setCellValue(averageScore);
            } else {
                avgCell.setCellValue("-");
            }

            row.createCell(9).setCellValue(grade);
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, Math.min(sheet.getColumnWidth(i) + 1000, 15000));
        }

        // Write to byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

    /**
     * Xuất thống kê đăng ký
     */
    public byte[] exportRegistrations(String keyword, Long periodId, Long companyId, 
                                     InternshipRegistration.RegistrationStatus status) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Thống kê đăng ký");

        CellStyle headerStyle = createHeaderStyle(workbook);

        // Title
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("THỐNG KÊ ĐĂNG KÝ THỰC TẬP");
        titleCell.setCellStyle(createTitleStyle(workbook));
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

        // Header
        int rowNum = 2;
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"Mã sinh viên", "Họ tên", "Lớp", "Công ty", "Đợt thực tập", "Trạng thái", "Ngày đăng ký"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Get all registrations (no pagination for export)
        List<InternshipRegistration> registrations = registrationRepository.findAll().stream()
            .filter(reg -> {
                if (keyword != null && !keyword.isEmpty()) {
                    String searchLower = keyword.toLowerCase();
                    boolean matches = (reg.getStudent() != null && 
                        reg.getStudent().getStudentCode() != null &&
                        reg.getStudent().getStudentCode().toLowerCase().contains(searchLower)) ||
                        (reg.getStudent() != null && reg.getStudent().getUser() != null &&
                        reg.getStudent().getUser().getFullName() != null &&
                        reg.getStudent().getUser().getFullName().toLowerCase().contains(searchLower)) ||
                        (reg.getCompany() != null && reg.getCompany().getName() != null &&
                        reg.getCompany().getName().toLowerCase().contains(searchLower));
                    if (!matches) return false;
                }
                if (periodId != null && (reg.getPeriod() == null || !reg.getPeriod().getId().equals(periodId))) {
                    return false;
                }
                if (companyId != null && (reg.getCompany() == null || !reg.getCompany().getId().equals(companyId))) {
                    return false;
                }
                if (status != null && reg.getStatus() != null && reg.getStatus() != status) {
                    return false;
                }
                return true;
            })
            .collect(Collectors.toList());

        // Data rows
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (InternshipRegistration reg : registrations) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(reg.getStudent() != null ? reg.getStudent().getStudentCode() : "");
            row.createCell(1).setCellValue(reg.getStudent() != null && reg.getStudent().getUser() != null 
                ? reg.getStudent().getUser().getFullName() : "");
            row.createCell(2).setCellValue(reg.getStudent() != null ? reg.getStudent().getClassName() : "");
            row.createCell(3).setCellValue(reg.getCompany() != null ? reg.getCompany().getName() : "");
            row.createCell(4).setCellValue(reg.getPeriod() != null ? reg.getPeriod().getName() : "");
            row.createCell(5).setCellValue(getStatusText(reg.getStatus()));
            row.createCell(6).setCellValue(reg.getCreatedAt() != null 
                ? reg.getCreatedAt().format(formatter) : "");
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, Math.min(sheet.getColumnWidth(i) + 1000, 15000));
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

    /**
     * Xuất thống kê đánh giá
     */
    public byte[] exportEvaluations(String keyword, Long periodId, Long companyId, 
                                    Evaluation.EvaluatorType evaluatorType) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Thống kê đánh giá");

        CellStyle headerStyle = createHeaderStyle(workbook);

        // Title
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("THỐNG KÊ ĐÁNH GIÁ");
        titleCell.setCellStyle(createTitleStyle(workbook));
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

        // Header
        int rowNum = 2;
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"Mã sinh viên", "Họ tên", "Công ty", "Người đánh giá", "Loại", 
                           "Điểm tổng", "Điểm kỹ năng", "Điểm thái độ", "Điểm kết quả", "Ngày đánh giá"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Get all evaluations
        List<Evaluation> evaluations = evaluationRepository.findAll().stream()
            .filter(eval -> {
                if (keyword != null && !keyword.isEmpty()) {
                    String searchLower = keyword.toLowerCase();
                    boolean matches = (eval.getStudent() != null && 
                        eval.getStudent().getStudentCode() != null &&
                        eval.getStudent().getStudentCode().toLowerCase().contains(searchLower)) ||
                        (eval.getStudent() != null && eval.getStudent().getUser() != null &&
                        eval.getStudent().getUser().getFullName() != null &&
                        eval.getStudent().getUser().getFullName().toLowerCase().contains(searchLower)) ||
                        (eval.getRegistration() != null && eval.getRegistration().getCompany() != null &&
                        eval.getRegistration().getCompany().getName() != null &&
                        eval.getRegistration().getCompany().getName().toLowerCase().contains(searchLower));
                    if (!matches) return false;
                }
                if (periodId != null && (eval.getRegistration() == null || 
                    eval.getRegistration().getPeriod() == null ||
                    !eval.getRegistration().getPeriod().getId().equals(periodId))) {
                    return false;
                }
                if (companyId != null && (eval.getRegistration() == null ||
                    eval.getRegistration().getCompany() == null ||
                    !eval.getRegistration().getCompany().getId().equals(companyId))) {
                    return false;
                }
                if (evaluatorType != null && eval.getEvaluatorType() != evaluatorType) {
                    return false;
                }
                return true;
            })
            .collect(Collectors.toList());

        // Data rows
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (Evaluation eval : evaluations) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(eval.getStudent() != null ? eval.getStudent().getStudentCode() : "");
            row.createCell(1).setCellValue(eval.getStudent() != null && eval.getStudent().getUser() != null 
                ? eval.getStudent().getUser().getFullName() : "");
            row.createCell(2).setCellValue(eval.getRegistration() != null && eval.getRegistration().getCompany() != null 
                ? eval.getRegistration().getCompany().getName() : "");
            
            String evaluatorName = "";
            if (eval.getEvaluatorType() == Evaluation.EvaluatorType.LECTURER && eval.getLecturer() != null) {
                evaluatorName = eval.getLecturer().getUser() != null ? eval.getLecturer().getUser().getFullName() : "";
            } else if (eval.getEvaluatorType() == Evaluation.EvaluatorType.COMPANY && eval.getCompany() != null) {
                evaluatorName = eval.getCompany().getName() != null ? eval.getCompany().getName() : "";
            }
            row.createCell(3).setCellValue(evaluatorName);
            
            row.createCell(4).setCellValue(eval.getEvaluatorType() == Evaluation.EvaluatorType.LECTURER ? "Giảng viên" : "Công ty");
            row.createCell(5).setCellValue(eval.getScore() != null ? eval.getScore() : 0.0);
            row.createCell(6).setCellValue(eval.getSkillScore() != null ? eval.getSkillScore() : 0.0);
            row.createCell(7).setCellValue(eval.getAttitudeScore() != null ? eval.getAttitudeScore() : 0.0);
            row.createCell(8).setCellValue(eval.getWorkResultScore() != null ? eval.getWorkResultScore() : 0.0);
            row.createCell(9).setCellValue(eval.getCreatedAt() != null 
                ? eval.getCreatedAt().format(formatter) : "");
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, Math.min(sheet.getColumnWidth(i) + 1000, 15000));
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createCenterStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private String getGrade(Double score) {
        if (score == null) return "-";
        if (score >= 9.0) return "Xuất sắc";
        if (score >= 8.0) return "Giỏi";
        if (score >= 7.0) return "Khá";
        if (score >= 5.0) return "Trung bình";
        return "Yếu";
    }

    private String getStatusText(InternshipRegistration.RegistrationStatus status) {
        if (status == null) return "N/A";
        return switch (status) {
            case APPROVED -> "Đã duyệt";
            case REJECTED -> "Đã từ chối";
            case PENDING -> "Chờ duyệt";
        };
    }
}

