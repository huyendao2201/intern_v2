package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.dto.StudentBulkImportResult;
import org.internshipmanagement.dto.StudentImportDTO;
import org.internshipmanagement.service.AdminService;
import org.internshipmanagement.service.DashboardService;
import org.internshipmanagement.service.ReportExportService;
import org.internshipmanagement.service.StudentImportService;
import org.internshipmanagement.service.StudentCompanyProposalService;
import org.internshipmanagement.service.UserService;
import org.internshipmanagement.repository.StudentRepository;
import org.internshipmanagement.repository.LecturerRepository;
import org.internshipmanagement.repository.InternshipPeriodRepository;
import org.internshipmanagement.repository.InternshipRegistrationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;
    private final DashboardService dashboardService;
    private final ReportExportService reportExportService;
    private final StudentImportService studentImportService;
    private final StudentCompanyProposalService proposalService;
    private final UserService userService;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final InternshipPeriodRepository internshipPeriodRepository;
    private final InternshipRegistrationRepository internshipRegistrationRepository;
    private final org.internshipmanagement.repository.CompanyRepository companyRepository;

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "0") int periodPage,
                           @RequestParam(defaultValue = "10") int periodSize,
                           @RequestParam(required = false) String periodKeyword,
                           @RequestParam(required = false) Boolean periodActive,
                           @RequestParam(required = false) Long periodLecturerId,
                           Model model) {
        try {
            // Get dashboard statistics
            DashboardService.DashboardStats stats = dashboardService.getAdminDashboardStats();
            
            // Get charts data
            Map<String, Long> studentsByClass = dashboardService.getStudentsByClass();
            Map<String, Long> registrationStatus = dashboardService.getRegistrationStatusDistribution();
            Map<String, Long> companiesByStatus = dashboardService.getCompaniesByStatus();
            
            // Get recent activities
            List<DashboardService.RecentActivity> recentActivities = dashboardService.getRecentActivities(10);
            
            // Get pending items for quick actions
            List<Company> pendingCompanies = adminService.getPendingCompanies(PageRequest.of(0, 5)).getContent();
            
            // Get periods with pagination and filters
            Pageable periodPageable = PageRequest.of(periodPage, periodSize);
            Page<InternshipPeriod> periods = adminService.getAllPeriods(periodKeyword, periodActive, periodLecturerId, periodPageable);
            
            // Get lecturers for filter
            List<Lecturer> lecturers = adminService.getAllLecturers();
            
            model.addAttribute("stats", stats);
            model.addAttribute("studentsByClass", studentsByClass);
            model.addAttribute("registrationStatus", registrationStatus);
            model.addAttribute("companiesByStatus", companiesByStatus);
            model.addAttribute("recentActivities", recentActivities);
            model.addAttribute("pendingCompanies", pendingCompanies);
            model.addAttribute("periods", periods);
            model.addAttribute("lecturers", lecturers);
            model.addAttribute("periodKeyword", periodKeyword);
            model.addAttribute("periodActive", periodActive);
            model.addAttribute("periodLecturerId", periodLecturerId);
            
            log.info("Dashboard loaded successfully with {} students, {} companies", 
                stats.getTotalStudents(), stats.getTotalCompanies());
        } catch (Exception e) {
            log.error("Error loading admin dashboard", e);
            e.printStackTrace();
            
            // Set default values to prevent template errors
            model.addAttribute("stats", new DashboardService.DashboardStats());
            model.addAttribute("studentsByClass", new HashMap<>());
            model.addAttribute("registrationStatus", new HashMap<>());
            model.addAttribute("companiesByStatus", new HashMap<>());
            model.addAttribute("recentActivities", List.of());
            model.addAttribute("pendingCompanies", List.of());
            model.addAttribute("periods", Page.empty());
            model.addAttribute("lecturers", List.of());
            model.addAttribute("periodKeyword", periodKeyword);
            model.addAttribute("periodActive", periodActive);
            model.addAttribute("periodLecturerId", periodLecturerId);
            model.addAttribute("error", "Lỗi khi tải dữ liệu dashboard: " + e.getMessage());
        }
        
        return "admin/dashboard-simple";
    }

    @GetMapping("/company-approval")
    public String companyApproval(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companies = adminService.getPendingCompanies(pageable);
        
        model.addAttribute("companies", companies);
        return "admin/company-approval";
    }

    @PostMapping("/approve-company/{companyId}")
    public String approveCompany(@PathVariable Long companyId,
                               @RequestParam Boolean approve,
                               RedirectAttributes redirectAttributes) {
        try {
            adminService.approveCompany(companyId, approve);
            redirectAttributes.addFlashAttribute("success", 
                approve ? "Đã phê duyệt công ty!" : "Đã từ chối công ty!");
        } catch (Exception e) {
            log.error("Error approving company", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/company-approval";
    }

    @GetMapping("/internship-periods")
    public String internshipPeriods(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) Boolean active,
                                   @RequestParam(required = false) Long lecturerId,
                                   Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<InternshipPeriod> periods = adminService.getAllPeriods(keyword, active, lecturerId, pageable);
        List<Lecturer> lecturers = adminService.getAllLecturers();
        
        model.addAttribute("periods", periods);
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("period", new InternshipPeriod());
        model.addAttribute("keyword", keyword);
        model.addAttribute("active", active);
        model.addAttribute("lecturerId", lecturerId);
        return "admin/internship-periods";
    }

    @PostMapping("/internship-periods")
    public String createPeriod(@ModelAttribute InternshipPeriod period,
                             @RequestParam(required = false) Long lecturerId,
                             RedirectAttributes redirectAttributes) {
        try {
            InternshipPeriod created = adminService.createPeriod(period);
            if (lecturerId != null) {
                adminService.assignLecturer(created.getId(), lecturerId);
            }
            redirectAttributes.addFlashAttribute("success", "Đã tạo kỳ thực tập!");
        } catch (Exception e) {
            log.error("Error creating period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/internship-periods";
    }

    @GetMapping("/statistics")
    @Transactional(readOnly = true)
    public String statistics(
            @RequestParam(defaultValue = "0") int regPage,
            @RequestParam(defaultValue = "10") int regSize,
            @RequestParam(defaultValue = "0") int evalPage,
            @RequestParam(defaultValue = "10") int evalSize,
            @RequestParam(required = false) String regKeyword,
            @RequestParam(required = false) Long regPeriodId,
            @RequestParam(required = false) Long regCompanyId,
            @RequestParam(required = false) String regStatus,
            @RequestParam(required = false) String evalKeyword,
            @RequestParam(required = false) Long evalPeriodId,
            @RequestParam(required = false) Long evalCompanyId,
            @RequestParam(required = false) String evalEvaluatorType,
            @RequestParam(required = false) Long scorePeriodId,
            @RequestParam(required = false) Long scoreCompanyId,
            Model model) {
        try {
            // Get all students for overview
            List<Student> students = adminService.getAllStudents();
            
            // Parse filter parameters
            InternshipRegistration.RegistrationStatus registrationStatus = null;
            if (regStatus != null && !regStatus.isEmpty()) {
                try {
                    registrationStatus = InternshipRegistration.RegistrationStatus.valueOf(regStatus.toUpperCase());
                } catch (IllegalArgumentException e) {
                    // Invalid status, ignore
                }
            }
            
            Evaluation.EvaluatorType evaluatorType = null;
            if (evalEvaluatorType != null && !evalEvaluatorType.isEmpty()) {
                try {
                    evaluatorType = Evaluation.EvaluatorType.valueOf(evalEvaluatorType.toUpperCase());
                } catch (IllegalArgumentException e) {
                    // Invalid type, ignore
                }
            }
            
            // Get filtered and paginated registrations
            Pageable regPageable = PageRequest.of(regPage, regSize);
            Page<InternshipRegistration> registrationsPage = adminService.getAllRegistrations(
                regKeyword, regPeriodId, regCompanyId, registrationStatus, regPageable);
            
            // Get filtered and paginated evaluations
            Pageable evalPageable = PageRequest.of(evalPage, evalSize);
            Page<Evaluation> evaluationsPage = adminService.getAllEvaluations(
                evalKeyword, evalPeriodId, evalCompanyId, evaluatorType, evalPageable);
            
            // Get all registrations and evaluations for statistics calculation
            List<InternshipRegistration> allRegistrations = adminService.getAllRegistrations();
            List<Evaluation> allEvaluations = adminService.getAllEvaluations();
            
            // Calculate average score
            double averageScore = 0.0;
            if (allEvaluations != null && !allEvaluations.isEmpty()) {
                double sum = allEvaluations.stream()
                    .filter(eval -> eval != null && eval.getScore() != null)
                    .mapToDouble(eval -> eval.getScore())
                    .sum();
                long count = allEvaluations.stream()
                    .filter(eval -> eval != null && eval.getScore() != null)
                    .count();
                if (count > 0) {
                    averageScore = sum / count;
                }
            }
            
            // Count approved registrations
            long approvedCount = 0L;
            if (allRegistrations != null) {
                approvedCount = allRegistrations.stream()
                    .filter(reg -> reg != null && reg.getStatus() != null && reg.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
                    .count();
            }
            
            // Count unique students with evaluations
            long evaluatedStudentsCount = 0L;
            if (allEvaluations != null) {
                evaluatedStudentsCount = allEvaluations.stream()
                    .filter(eval -> eval != null && eval.getStudent() != null && eval.getStudent().getId() != null)
                    .map(eval -> eval.getStudent().getId())
                    .distinct()
                    .count();
            }
            
            // Calculate approval rate
            double approvalRate = 0.0;
            if (allRegistrations != null && !allRegistrations.isEmpty()) {
                approvalRate = (approvedCount * 100.0) / allRegistrations.size();
            }
            
            // Get student scores (không trùng lặp)
            List<org.internshipmanagement.dto.StudentScoreDTO> studentScores = 
                adminService.getStudentScores(scorePeriodId, scoreCompanyId);
            
            // Get filter options
            List<InternshipPeriod> periods = adminService.getAllPeriods();
            List<Company> companies = adminService.getAllCompanies(null, Company.ApprovalStatus.APPROVED, PageRequest.of(0, 1000)).getContent();
            
            // Ensure lists are not null
            if (students == null) students = List.of();
            if (studentScores == null) studentScores = List.of();
            if (periods == null) periods = List.of();
            if (companies == null) companies = List.of();
            
            model.addAttribute("students", students);
            model.addAttribute("registrations", registrationsPage);
            model.addAttribute("evaluations", evaluationsPage);
            model.addAttribute("studentScores", studentScores);
            model.addAttribute("averageScore", averageScore);
            model.addAttribute("approvedCount", approvedCount);
            model.addAttribute("evaluatedStudentsCount", evaluatedStudentsCount);
            model.addAttribute("approvalRate", approvalRate);
            
            // Filter parameters
            model.addAttribute("regKeyword", regKeyword);
            model.addAttribute("regPeriodId", regPeriodId);
            model.addAttribute("regCompanyId", regCompanyId);
            model.addAttribute("regStatus", regStatus);
            model.addAttribute("evalKeyword", evalKeyword);
            model.addAttribute("evalPeriodId", evalPeriodId);
            model.addAttribute("evalCompanyId", evalCompanyId);
            model.addAttribute("evalEvaluatorType", evalEvaluatorType);
            model.addAttribute("scorePeriodId", scorePeriodId);
            model.addAttribute("scoreCompanyId", scoreCompanyId);
            
            // Filter options
            model.addAttribute("periods", periods);
            model.addAttribute("companies", companies);
        } catch (Exception e) {
            log.error("Error loading statistics", e);
            model.addAttribute("error", "Lỗi khi tải dữ liệu thống kê: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
            model.addAttribute("students", List.of());
            model.addAttribute("registrations", Page.empty());
            model.addAttribute("evaluations", Page.empty());
            model.addAttribute("studentScores", List.of());
            model.addAttribute("averageScore", 0.0);
            model.addAttribute("approvedCount", 0L);
            model.addAttribute("evaluatedStudentsCount", 0L);
            model.addAttribute("approvalRate", 0.0);
            model.addAttribute("periods", List.of());
            model.addAttribute("companies", List.of());
        }
        
        return "admin/statistics";
    }

    @GetMapping("/statistics/export/score-sheet")
    public ResponseEntity<byte[]> exportScoreSheet(
            @RequestParam(required = false) Long periodId,
            @RequestParam(required = false) Long companyId) {
        try {
            byte[] excelBytes = reportExportService.exportScoreSheet(periodId, companyId);
            
            String filename = "BangDiemThucTap_" + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(excelBytes);
        } catch (IOException e) {
            log.error("Error exporting score sheet", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/statistics/export/registrations")
    public ResponseEntity<byte[]> exportRegistrations(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long periodId,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String status) {
        try {
            InternshipRegistration.RegistrationStatus regStatus = null;
            if (status != null && !status.isEmpty()) {
                try {
                    regStatus = InternshipRegistration.RegistrationStatus.valueOf(status.toUpperCase());
                } catch (IllegalArgumentException e) {
                    // Invalid status, ignore
                }
            }
            
            byte[] excelBytes = reportExportService.exportRegistrations(
                keyword, periodId, companyId, regStatus);
            
            String filename = "ThongKeDangKy_" + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(excelBytes);
        } catch (IOException e) {
            log.error("Error exporting registrations", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/statistics/export/evaluations")
    public ResponseEntity<byte[]> exportEvaluations(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long periodId,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String evaluatorType) {
        try {
            Evaluation.EvaluatorType evalType = null;
            if (evaluatorType != null && !evaluatorType.isEmpty()) {
                try {
                    evalType = Evaluation.EvaluatorType.valueOf(evaluatorType.toUpperCase());
                } catch (IllegalArgumentException e) {
                    // Invalid type, ignore
                }
            }
            
            byte[] excelBytes = reportExportService.exportEvaluations(
                keyword, periodId, companyId, evalType);
            
            String filename = "ThongKeDanhGia_" + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(excelBytes);
        } catch (IOException e) {
            log.error("Error exporting evaluations", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/internship-periods/{periodId}/update")
    public String updatePeriod(@PathVariable Long periodId,
                             @RequestParam String name,
                             @RequestParam LocalDate startDate,
                             @RequestParam LocalDate endDate,
                             @RequestParam(required = false) LocalDate registrationStart,
                             @RequestParam(required = false) LocalDate registrationEnd,
                             @RequestParam(required = false) LocalDate reportDeadline,
                             @RequestParam(required = false) String description,
                             @RequestParam(required = false, defaultValue = "false") Boolean active,
                             @RequestParam(required = false) Long lecturerId,
                             RedirectAttributes redirectAttributes) {
        try {
            InternshipPeriod existingPeriod = internshipPeriodRepository.findById(periodId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy kỳ thực tập!"));
            
            existingPeriod.setName(name);
            existingPeriod.setStartDate(startDate);
            existingPeriod.setEndDate(endDate);
            existingPeriod.setRegistrationStart(registrationStart);
            existingPeriod.setRegistrationEnd(registrationEnd);
            existingPeriod.setReportDeadline(reportDeadline);
            existingPeriod.setDescription(description);
            existingPeriod.setActive(active);
            
            // Set lecturer
            if (lecturerId != null) {
                Lecturer lecturer = lecturerRepository.findById(lecturerId).orElse(null);
                existingPeriod.setLecturer(lecturer);
            } else {
                existingPeriod.setLecturer(null);
            }
            
            internshipPeriodRepository.save(existingPeriod);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật kỳ thực tập thành công!");
        } catch (Exception e) {
            log.error("Error updating period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/internship-periods";
    }

    @PostMapping("/internship-periods/{periodId}/delete")
    public String deletePeriod(@PathVariable Long periodId,
                              RedirectAttributes redirectAttributes) {
        try {
            adminService.deletePeriod(periodId);
            redirectAttributes.addFlashAttribute("success", "Đã xóa kỳ thực tập!");
        } catch (Exception e) {
            log.error("Error deleting period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/internship-periods";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        Admin admin = adminService.getCurrentAdmin()
            .orElseThrow(() -> new RuntimeException("Admin not found"));
        model.addAttribute("admin", admin);
        return "admin/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute Admin admin,
                               RedirectAttributes redirectAttributes) {
        try {
            adminService.updateAdminProfile(admin);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật thông tin quản trị viên!");
        } catch (Exception e) {
            log.error("Error updating admin profile", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/profile";
    }

    @PostMapping("/internship-periods/{periodId}/assign-lecturer")
    public String assignLecturer(@PathVariable Long periodId,
                                @RequestParam(required = false) Long lecturerId,
                                RedirectAttributes redirectAttributes) {
        try {
            adminService.assignLecturer(periodId, lecturerId);
            redirectAttributes.addFlashAttribute("success", 
                lecturerId != null ? "Đã phân công giảng viên!" : "Đã gỡ phân công giảng viên!");
        } catch (Exception e) {
            log.error("Error assigning lecturer", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/internship-periods";
    }

    @GetMapping("/registrations")
    public String registrations(Model model) {
        List<InternshipPeriod> periods = adminService.getAllPeriods();
        // Add pending count for each period
        periods.forEach(period -> {
            long pendingCount = adminService.getPendingRegistrationsCountByPeriod(period.getId());
            period.setPendingCount(pendingCount);
        });
        model.addAttribute("periods", periods);
        return "admin/registrations";
    }

    @GetMapping("/registrations/{periodId}")
    public String registrationsByPeriod(@PathVariable Long periodId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String keyword,
                                       Model model) {
        try {
            InternshipPeriod period = adminService.getAllPeriods().stream()
                .filter(p -> p.getId().equals(periodId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Period not found"));
            
            Pageable pageable = PageRequest.of(page, size);
            Page<InternshipRegistration> registrations = adminService.getPendingRegistrationsByPeriod(
                periodId, keyword, pageable);
            
            model.addAttribute("period", period);
            model.addAttribute("registrations", registrations);
            model.addAttribute("keyword", keyword);
        } catch (Exception e) {
            log.error("Error loading registrations for period", e);
            model.addAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "admin/registrations-detail";
    }

    @PostMapping("/approve-registration/{registrationId}")
    public String approveRegistration(@PathVariable Long registrationId,
                                     @RequestParam Boolean approve,
                                     @RequestParam(required = false) Long periodId,
                                     RedirectAttributes redirectAttributes) {
        try {
            adminService.approveRegistration(registrationId, approve);
            redirectAttributes.addFlashAttribute("success", 
                approve ? "Đã phê duyệt đăng ký!" : "Đã từ chối đăng ký!");
        } catch (Exception e) {
            log.error("Error approving registration", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        if (periodId != null) {
            return "redirect:/admin/registrations/" + periodId;
        }
        return "redirect:/admin/registrations";
    }

    // Student Management - Redirect to class-based management
    @GetMapping("/students")
    public String students() {
        // Redirect to class management page
        return "redirect:/admin/classes";
    }
    
    // Old student list endpoint (kept for backward compatibility if needed)
    @GetMapping("/students/all")
    public String allStudents(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword,
                          Model model) {
        try {
            log.debug("Loading all students page - page: {}, size: {}, keyword: {}", page, size, keyword);
            Pageable pageable = PageRequest.of(page, size);
            
            log.debug("Calling getAllStudents");
            Page<Student> students = adminService.getAllStudents(keyword, pageable);
            log.debug("Found {} students", students.getTotalElements());
            
            log.debug("Calling getAllLecturers");
            List<Lecturer> lecturers = adminService.getAllLecturers();
            log.debug("Found {} lecturers", lecturers.size());
            
            // Get current internship periods for each student
            log.debug("Building student periods map");
            Map<Long, InternshipPeriod> studentPeriods = new HashMap<>();
            for (Student student : students.getContent()) {
                if (student.getId() == null) {
                    continue;
                }
                try {
                    List<InternshipRegistration> registrations = internshipRegistrationRepository.findByStudent(student);
                    InternshipPeriod period = registrations.stream()
                        .filter(r -> r.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
                        .map(InternshipRegistration::getPeriod)
                        .filter(p -> p != null)
                        .findFirst()
                        .orElse(null);
                    // Only add to map if period is not null
                    if (period != null) {
                        studentPeriods.put(student.getId(), period);
                    }
                } catch (Exception e) {
                    log.error("Error getting period for student {}", student.getId(), e);
                    // Don't add to map if there's an error
                }
            }
            log.debug("Built student periods map with {} entries", studentPeriods.size());
            
            model.addAttribute("students", students);
            model.addAttribute("lecturers", lecturers);
            model.addAttribute("studentPeriods", studentPeriods);
            model.addAttribute("keyword", keyword);
            log.debug("Successfully loaded students page");
        } catch (Exception e) {
            log.error("Error loading students page", e);
            String errorMessage = e.getMessage();
            if (errorMessage == null || errorMessage.trim().isEmpty()) {
                errorMessage = e.getClass().getSimpleName() + " at " + e.getStackTrace()[0].toString();
            }
            model.addAttribute("error", "Lỗi khi tải danh sách sinh viên: " + errorMessage);
            // Return empty page with error message instead of redirecting
            model.addAttribute("students", Page.empty());
            model.addAttribute("lecturers", List.of());
            model.addAttribute("studentPeriods", Map.of());
        }
        return "admin/students";
    }

    @GetMapping("/students/{studentId}")
    public String studentDetail(@PathVariable Long studentId, Model model) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Get current internship period for this student
        InternshipPeriod currentPeriod = internshipRegistrationRepository.findByStudent(student).stream()
            .filter(r -> r.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
            .map(InternshipRegistration::getPeriod)
            .findFirst()
            .orElse(null);
        
        List<Lecturer> lecturers = adminService.getAllLecturers();
        model.addAttribute("student", student);
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("currentPeriod", currentPeriod);
        return "admin/student-detail";
    }

    @PostMapping("/students/{studentId}/update")
    public String updateStudent(@PathVariable Long studentId,
                               @ModelAttribute Student student,
                               RedirectAttributes redirectAttributes) {
        try {
            adminService.updateStudent(studentId, student);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật thông tin sinh viên!");
        } catch (Exception e) {
            log.error("Error updating student", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/students/" + studentId;
    }

    @PostMapping("/students/{studentId}/delete")
    public String deleteStudent(@PathVariable Long studentId,
                                RedirectAttributes redirectAttributes) {
        try {
            adminService.deleteStudent(studentId);
            redirectAttributes.addFlashAttribute("success", "Đã xóa sinh viên!");
        } catch (Exception e) {
            log.error("Error deleting student", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/students";
    }

    // Lecturer Management
    @GetMapping("/lecturers")
    public String lecturers(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String keyword,
                           Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Lecturer> lecturers = adminService.getAllLecturers(keyword, pageable);
        
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("keyword", keyword);
        return "admin/lecturers";
    }

    @GetMapping("/lecturers/{lecturerId}")
    public String lecturerDetail(@PathVariable Long lecturerId, Model model) {
        Lecturer lecturer = lecturerRepository.findById(lecturerId)
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        List<InternshipPeriod> periods = internshipPeriodRepository.findByLecturer(lecturer);
        
        model.addAttribute("lecturer", lecturer);
        model.addAttribute("periods", periods);
        return "admin/lecturer-detail";
    }

    @PostMapping("/lecturers/{lecturerId}/update")
    public String updateLecturer(@PathVariable Long lecturerId,
                                @ModelAttribute Lecturer lecturer,
                                RedirectAttributes redirectAttributes) {
        try {
            adminService.updateLecturer(lecturerId, lecturer);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật thông tin giảng viên!");
        } catch (Exception e) {
            log.error("Error updating lecturer", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/lecturers/" + lecturerId;
    }

    @PostMapping("/lecturers/{lecturerId}/delete")
    public String deleteLecturer(@PathVariable Long lecturerId,
                                RedirectAttributes redirectAttributes) {
        try {
            adminService.deleteLecturer(lecturerId);
            redirectAttributes.addFlashAttribute("success", "Đã xóa giảng viên!");
        } catch (Exception e) {
            log.error("Error deleting lecturer", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/lecturers";
    }

    // Company Management
    @GetMapping("/companies")
    public String companies(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(required = false) String status,
                           Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Company.ApprovalStatus approvalStatus = null;
        if (status != null && !status.isEmpty()) {
            try {
                approvalStatus = Company.ApprovalStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid status, ignore
            }
        }
        Page<Company> companies = adminService.getAllCompanies(keyword, approvalStatus, pageable);
        List<Lecturer> lecturers = adminService.getAllLecturers();
        
        model.addAttribute("companies", companies);
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "admin/companies";
    }

    @GetMapping("/companies/{companyId}")
    public String companyDetail(@PathVariable Long companyId, Model model) {
        Company company = companyRepository.findById(companyId)
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        List<Lecturer> lecturers = adminService.getAllLecturers();
        model.addAttribute("company", company);
        model.addAttribute("lecturers", lecturers);
        return "admin/company-detail-simple";
    }

    @PostMapping("/companies/{companyId}/update")
    public String updateCompany(@PathVariable Long companyId,
                               @ModelAttribute Company company,
                               RedirectAttributes redirectAttributes) {
        try {
            adminService.updateCompany(companyId, company);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật thông tin công ty!");
        } catch (Exception e) {
            log.error("Error updating company", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/companies/" + companyId;
    }

    @PostMapping("/companies/{companyId}/delete")
    public String deleteCompany(@PathVariable Long companyId,
                               RedirectAttributes redirectAttributes) {
        try {
            adminService.deleteCompany(companyId);
            redirectAttributes.addFlashAttribute("success", "Đã xóa công ty!");
        } catch (Exception e) {
            log.error("Error deleting company", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/companies";
    }

    // ==================== STUDENT BULK IMPORT ====================

    /**
     * Show student bulk import form
     */
    @GetMapping("/students/bulk-import")
    public String showBulkImportForm(Model model) {
        model.addAttribute("studentDTO", new StudentImportDTO());
        return "admin/student-bulk-import";
    }

    /**
     * Add single student manually
     */
    @PostMapping("/students/add-manual")
    public String addStudentManually(@ModelAttribute StudentImportDTO studentDTO,
                                    RedirectAttributes redirectAttributes) {
        try {
            studentImportService.addStudent(studentDTO);
            redirectAttributes.addFlashAttribute("success", 
                "Đã thêm sinh viên: " + studentDTO.getFullName());
            log.info("Admin added student manually: {}", studentDTO.getStudentCode());
        } catch (Exception e) {
            log.error("Error adding student manually", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/students/bulk-import";
    }

    /**
     * Import students from Excel file
     */
    @PostMapping("/students/import-excel")
    public String importStudentsFromExcel(@RequestParam("file") org.springframework.web.multipart.MultipartFile file,
                                         RedirectAttributes redirectAttributes) {
        try {
            if (file.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Vui lòng chọn file Excel!");
                return "redirect:/admin/students/bulk-import";
            }

            // Validate file extension
            String filename = file.getOriginalFilename();
            if (filename == null || !filename.toLowerCase().endsWith(".xlsx")) {
                redirectAttributes.addFlashAttribute("error", 
                    "File không hợp lệ! Vui lòng chọn file Excel (.xlsx)");
                return "redirect:/admin/students/bulk-import";
            }

            StudentBulkImportResult result = studentImportService.importFromExcel(file);
            
            if (result.hasErrors()) {
                redirectAttributes.addFlashAttribute("warning", 
                    String.format("Import hoàn tất: %d thành công, %d thất bại", 
                        result.getSuccessCount(), result.getFailureCount()));
                redirectAttributes.addFlashAttribute("importResult", result);
            } else {
                redirectAttributes.addFlashAttribute("success", 
                    String.format("Import thành công %d sinh viên!", result.getSuccessCount()));
            }
            
            log.info("Admin imported students from Excel: {} success, {} failed", 
                result.getSuccessCount(), result.getFailureCount());
            
        } catch (IOException e) {
            log.error("Error reading Excel file", e);
            redirectAttributes.addFlashAttribute("error", 
                "Lỗi đọc file Excel: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error importing students", e);
            redirectAttributes.addFlashAttribute("error", 
                "Lỗi import sinh viên: " + e.getMessage());
        }
        
        return "redirect:/admin/students/bulk-import";
    }

    /**
     * Download Excel template for student import
     */
    @GetMapping("/students/download-template")
    public ResponseEntity<byte[]> downloadStudentTemplate() {
        try {
            byte[] template = studentImportService.generateExcelTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", 
                "Mau_Danh_Sach_Sinh_Vien.xlsx");
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(template);
                
        } catch (Exception e) {
            log.error("Error generating template", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ==================== COMPANY PROPOSALS ====================
    
    @GetMapping("/company-proposals")
    public String companyProposals(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(required = false) Long periodId,
                                   Model model) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            
            // Parse status
            StudentCompanyProposal.ApprovalStatus approvalStatus = null;
            if (status != null && !status.isEmpty()) {
                try {
                    approvalStatus = StudentCompanyProposal.ApprovalStatus.valueOf(status);
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid status: {}", status);
                }
            }
            
            // Get proposals with filters
            Page<StudentCompanyProposal> proposals = proposalService.getAllProposals(keyword, approvalStatus, periodId, pageable);
            
            // Get all periods for filter
            List<InternshipPeriod> periods = internshipPeriodRepository.findAll();
            
            // Get statistics
            long pendingCount = proposalService.getPendingProposalsCount();
            
            model.addAttribute("proposals", proposals);
            model.addAttribute("periods", periods);
            model.addAttribute("keyword", keyword);
            model.addAttribute("selectedStatus", status);
            model.addAttribute("selectedPeriodId", periodId);
            model.addAttribute("pendingCount", pendingCount);
            
            log.info("Loaded {} company proposals", proposals.getTotalElements());
            
        } catch (Exception e) {
            log.error("Error loading company proposals", e);
            model.addAttribute("error", "Lỗi khi tải danh sách đề xuất: " + e.getMessage());
        }
        
        return "admin/company-proposals";
    }
    
    @PostMapping("/company-proposals/{proposalId}/approve")
    public String approveProposal(@PathVariable Long proposalId,
                                  RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.getCurrentUser()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng hiện tại"));
            
            StudentCompanyProposal proposal = proposalService.approveProposal(proposalId, currentUser);
            
            redirectAttributes.addFlashAttribute("success", 
                "Đã duyệt đề xuất công ty: " + proposal.getCompanyName() + 
                ". Công ty và đơn đăng ký đã được tạo tự động.");
            
            log.info("Admin {} approved proposal {}", currentUser.getEmail(), proposalId);
            
        } catch (Exception e) {
            log.error("Error approving proposal", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi khi duyệt đề xuất: " + e.getMessage());
        }
        
        return "redirect:/admin/company-proposals";
    }
    
    @PostMapping("/company-proposals/{proposalId}/reject")
    public String rejectProposal(@PathVariable Long proposalId,
                                 @RequestParam String reason,
                                 RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.getCurrentUser()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng hiện tại"));
            
            StudentCompanyProposal proposal = proposalService.rejectProposal(proposalId, reason, currentUser);
            
            redirectAttributes.addFlashAttribute("success", 
                "Đã từ chối đề xuất công ty: " + proposal.getCompanyName());
            
            log.info("Admin {} rejected proposal {}", currentUser.getEmail(), proposalId);
            
        } catch (Exception e) {
            log.error("Error rejecting proposal", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi khi từ chối đề xuất: " + e.getMessage());
        }
        
        return "redirect:/admin/company-proposals";
    }
    
    @GetMapping("/company-proposals/{proposalId}/details")
    @ResponseBody
    public ResponseEntity<?> getProposalDetails(@PathVariable Long proposalId) {
        try {
            StudentCompanyProposal proposal = proposalService.getProposalById(proposalId);
            return ResponseEntity.ok(proposal);
        } catch (RuntimeException e) {
            log.error("Proposal not found: {}", proposalId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error getting proposal details", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    // ==================== PERIOD PROPOSAL ACTIONS ====================
    
    @PostMapping("/periods/{periodId}/proposals/{proposalId}/approve")
    public String approvePeriodProposal(@PathVariable Long periodId,
                                       @PathVariable Long proposalId,
                                       RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.getCurrentUser()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng hiện tại"));
            
            StudentCompanyProposal proposal = proposalService.approveProposal(proposalId, currentUser);
            
            redirectAttributes.addFlashAttribute("success", 
                "Đã duyệt đề xuất công ty: " + proposal.getCompanyName() + 
                ". Công ty và đơn đăng ký đã được tạo tự động.");
            
            log.info("Admin {} approved proposal {} from period {}", 
                currentUser.getEmail(), proposalId, periodId);
            
        } catch (Exception e) {
            log.error("Error approving proposal", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi khi duyệt đề xuất: " + e.getMessage());
        }
        
        return "redirect:/admin/periods/" + periodId + "/details";
    }
    
    @PostMapping("/periods/{periodId}/proposals/{proposalId}/reject")
    public String rejectPeriodProposal(@PathVariable Long periodId,
                                      @PathVariable Long proposalId,
                                      @RequestParam String reason,
                                      RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.getCurrentUser()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng hiện tại"));
            
            StudentCompanyProposal proposal = proposalService.rejectProposal(proposalId, reason, currentUser);
            
            redirectAttributes.addFlashAttribute("success", 
                "Đã từ chối đề xuất công ty: " + proposal.getCompanyName());
            
            log.info("Admin {} rejected proposal {} from period {}", 
                currentUser.getEmail(), proposalId, periodId);
            
        } catch (Exception e) {
            log.error("Error rejecting proposal", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi khi từ chối đề xuất: " + e.getMessage());
        }
        
        return "redirect:/admin/periods/" + periodId + "/details";
    }
}

