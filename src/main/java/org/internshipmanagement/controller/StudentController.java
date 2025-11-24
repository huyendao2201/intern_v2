package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.service.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
@Slf4j
public class StudentController {

    private final StudentService studentService;
    private final FileStorageService fileStorageService;
    private final StudentCompanyProposalService proposalService;
    private final org.internshipmanagement.repository.InternshipPeriodRepository periodRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        log.info("=== Student Dashboard Access ===");
        
        // Initialize default values first
        model.addAttribute("registrations", List.of());
        model.addAttribute("proposals", List.of());
        model.addAttribute("progress", List.of());
        model.addAttribute("reports", List.of());
        model.addAttribute("evaluations", List.of());
        model.addAttribute("reportPeriods", List.of());
        model.addAttribute("progressPercentage", 0.0);
        
        try {
            Optional<Student> studentOpt = studentService.getCurrentStudent();
            log.info("getCurrentStudent result: {}", studentOpt.isPresent() ? "Found" : "Empty");
            
            if (studentOpt.isEmpty()) {
                log.warn("Student profile not found, redirecting to registration");
                return "redirect:/register/profile/student";
            }
            
            Student student = studentOpt.get();
            log.info("Student found: ID={}, Name={}", student.getId(), 
                     student.getUser() != null ? student.getUser().getFullName() : "NO USER");
            
            if (student.getUser() == null) {
                log.error("Student has no user associated, redirecting to registration");
                return "redirect:/register/profile/student";
            }
            
            // Add student to model
            model.addAttribute("student", student);
            
            // Load dashboard data
            loadDashboardData(model, student);
            
        } catch (Exception e) {
            log.error("=== CRITICAL ERROR in Student Dashboard ===", e);
            log.error("Error class: {}", e.getClass().getName());
            log.error("Error message: {}", e.getMessage());
            e.printStackTrace();
            
            model.addAttribute("error", "Lỗi khi tải dashboard: " + e.getMessage());
        }
        
        return "student/dashboard";
    }
    
    private void loadDashboardData(Model model, Student student) {
        // Get data safely - these methods may throw exceptions if student is invalid
        // Use empty lists as defaults to avoid null pointer exceptions
        List<InternshipRegistration> registrations = List.of();
        List<StudentCompanyProposal> proposals = List.of();
        List<InternshipProgress> progress = List.of();
        List<Report> reports = List.of();
        List<Evaluation> evaluations = List.of();
        List<ReportPeriod> reportPeriods = List.of();
        Double progressPercentage = 0.0;
        String errorMessage = null;
        
        try {
            registrations = studentService.getMyRegistrations();
        } catch (RuntimeException e) {
            log.warn("Error getting registrations: {}", e.getMessage());
            errorMessage = "Không thể tải danh sách đăng ký thực tập";
        } catch (Exception e) {
            log.error("Unexpected error getting registrations", e);
            errorMessage = "Có lỗi xảy ra khi tải dữ liệu";
        }
        
        // Load student's company proposals
        try {
            proposals = proposalService.getStudentProposals(student);
            log.info("Loaded {} proposals for student", proposals.size());
        } catch (RuntimeException e) {
            log.warn("Error getting proposals: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error getting proposals", e);
        }
        
        try {
            progress = studentService.getMyProgress();
        } catch (RuntimeException e) {
            log.warn("Error getting progress: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error getting progress", e);
        }
        
        try {
            reports = studentService.getMyReports();
        } catch (RuntimeException e) {
            log.warn("Error getting reports: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error getting reports", e);
        }
        
        try {
            evaluations = studentService.getMyEvaluations();
        } catch (RuntimeException e) {
            log.warn("Error getting evaluations: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error getting evaluations", e);
        }
        
        try {
            progressPercentage = studentService.calculateProgress();
        } catch (RuntimeException e) {
            log.warn("Error calculating progress: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error calculating progress", e);
        }
        
        try {
            reportPeriods = studentService.getActiveReportPeriods();
        } catch (RuntimeException e) {
            log.warn("Error getting report periods: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error getting report periods", e);
        }

        // Load current active period
        InternshipPeriod currentPeriod = null;
        try {
            currentPeriod = periodRepository.findByActiveTrue().orElse(null);
        } catch (Exception e) {
            log.warn("Error getting current period: {}", e.getMessage());
        }
        
        model.addAttribute("student", student);
        model.addAttribute("registrations", registrations);
        model.addAttribute("proposals", proposals);
        model.addAttribute("progress", progress);
        model.addAttribute("reports", reports);
        model.addAttribute("evaluations", evaluations);
        model.addAttribute("reportPeriods", reportPeriods);
        model.addAttribute("progressPercentage", progressPercentage);
        model.addAttribute("currentPeriod", currentPeriod);
        
        // Add error message if any
        if (errorMessage != null) {
            model.addAttribute("error", errorMessage);
        }
    }

    @GetMapping("/periods")
    public String periods(Model model) {
        List<InternshipPeriod> periods = studentService.getAvailablePeriods();
        Pageable pageable = PageRequest.of(0, 1000); // Get all approved companies
        Page<Company> allCompanies = studentService.getApprovedCompanies(null, pageable);
        
        model.addAttribute("periods", periods);
        model.addAttribute("allCompanies", allCompanies.getContent());
        return "student/periods";
    }

    @PostMapping("/register-period")
    public String registerPeriod(@RequestParam Long periodId,
                                @RequestParam Long companyId,
                                @RequestParam(required = false) String notes,
                                RedirectAttributes redirectAttributes) {
        try {
            studentService.registerPeriod(periodId, companyId, notes);
            redirectAttributes.addFlashAttribute("success", "Đăng ký đợt thực tập thành công! Đang chờ duyệt.");
        } catch (Exception e) {
            log.error("Error registering period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/student/periods";
    }

    @GetMapping("/progress")
    public String progress(Model model) {
        List<InternshipProgress> progress = studentService.getMyProgress();
        model.addAttribute("progress", progress);
        return "student/progress";
    }

    @PostMapping("/progress")
    public String addProgress(@RequestParam Integer week,
                             @RequestParam LocalDate progressDate,
                             @RequestParam String content,
                             @RequestParam(required = false) MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        try {
            studentService.addProgress(week, progressDate, content, file);
            redirectAttributes.addFlashAttribute("success", "Nhật ký đã được lưu!");
        } catch (Exception e) {
            log.error("Error adding progress", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/student/progress";
    }

    @GetMapping("/upload-report")
    public String uploadReport(Model model) {
        List<Report> reports = studentService.getMyReports();
        List<ReportPeriod> availablePeriods = studentService.getAvailableReportPeriods();
        List<ReportPeriod> allPeriods = studentService.getAllReportPeriodsForMyPeriod();
        Double progressPercentage = studentService.calculateProgress();
        
        // Get all internship periods related to student (from registrations and report periods)
        List<InternshipPeriod> internshipPeriods = new ArrayList<>();
        try {
            // Get periods from registrations
            List<InternshipRegistration> registrations = studentService.getMyRegistrations();
            List<InternshipPeriod> periodsFromRegistrations = registrations.stream()
                .map(InternshipRegistration::getPeriod)
                .filter(p -> p != null)
                .collect(Collectors.toList());
            
            log.info("Periods from registrations: {}", periodsFromRegistrations.size());
            
            // Get periods from available report periods
            List<InternshipPeriod> periodsFromReports = availablePeriods.stream()
                .map(ReportPeriod::getPeriod)
                .filter(p -> p != null)
                .collect(Collectors.toList());
            
            log.info("Periods from report periods: {}", periodsFromReports.size());
            log.info("Available report periods: {}", availablePeriods.size());
            
            // Combine and remove duplicates by ID
            java.util.Set<Long> seenIds = new java.util.HashSet<>();
            internshipPeriods.addAll(periodsFromRegistrations);
            internshipPeriods.addAll(periodsFromReports);
            internshipPeriods = internshipPeriods.stream()
                .filter(p -> p.getId() != null && seenIds.add(p.getId()))
                .collect(Collectors.toList());
            
            log.info("Total unique internship periods for filter: {}", internshipPeriods.size());
            if (!internshipPeriods.isEmpty()) {
                log.info("Internship periods: {}", internshipPeriods.stream()
                    .map(InternshipPeriod::getName)
                    .collect(Collectors.joining(", ")));
            }
                
        } catch (Exception e) {
            log.error("Error loading internship periods", e);
        }
        
        model.addAttribute("reports", reports);
        model.addAttribute("availablePeriods", availablePeriods);
        model.addAttribute("allPeriods", allPeriods);
        model.addAttribute("progressPercentage", progressPercentage);
        model.addAttribute("internshipPeriods", internshipPeriods);
        return "student/upload-report";
    }

    @PostMapping("/upload-report")
    public String submitReport(@RequestParam Long reportPeriodId,
                             @RequestParam String title,
                             @RequestParam(required = false) String description,
                             @RequestParam MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        try {
            studentService.submitReport(reportPeriodId, title, description, file);
            redirectAttributes.addFlashAttribute("success", "Báo cáo đã được nộp thành công!");
        } catch (Exception e) {
            log.error("Error submitting report", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/student/upload-report";
    }

    @GetMapping("/evaluation")
    public String evaluation(Model model) {
        List<Evaluation> evaluations = studentService.getMyEvaluations();
        model.addAttribute("evaluations", evaluations);
        return "student/evaluation";
    }
}

