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
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
@Slf4j
public class StudentController {

    private final StudentService studentService;
    private final FileStorageService fileStorageService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Optional<Student> studentOpt = studentService.getCurrentStudent();
        
        // If student profile doesn't exist, redirect to registration
        if (studentOpt.isEmpty()) {
            log.warn("Student profile not found, redirecting to registration");
            return "redirect:/register/profile/student";
        }
        
        Student student = studentOpt.get();
        
        // Validate student has user
        if (student.getUser() == null) {
            log.error("Student has no user associated, redirecting to registration");
            return "redirect:/register/profile/student";
        }
        
        // Get data safely - these methods may throw exceptions if student is invalid
        // Use empty lists as defaults to avoid null pointer exceptions
        List<InternshipRegistration> registrations = List.of();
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

        model.addAttribute("student", student);
        model.addAttribute("registrations", registrations);
        model.addAttribute("progress", progress);
        model.addAttribute("reports", reports);
        model.addAttribute("evaluations", evaluations);
        model.addAttribute("reportPeriods", reportPeriods);
        model.addAttribute("progressPercentage", progressPercentage);
        
        // Add error message if any
        if (errorMessage != null) {
            model.addAttribute("error", errorMessage);
        }
        
        return "student/dashboard";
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
        
        model.addAttribute("reports", reports);
        model.addAttribute("availablePeriods", availablePeriods);
        model.addAttribute("allPeriods", allPeriods);
        model.addAttribute("progressPercentage", progressPercentage);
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

