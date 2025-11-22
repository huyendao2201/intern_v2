package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.service.CompanyService;
import org.internshipmanagement.repository.InternshipPeriodRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/company")
@RequiredArgsConstructor
@Slf4j
public class CompanyController {

    private final CompanyService companyService;
    private final InternshipPeriodRepository periodRepository;

    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public String dashboard(Model model) {
        try {
            Company company = companyService.getCurrentCompany()
                .orElseThrow(() -> new RuntimeException("Company not found"));
            
            log.debug("Loading dashboard for company: {}", company.getId());
            
            List<InternshipRegistration> requests = companyService.getStudentRequests();
            log.debug("Found {} requests for company", requests.size());
            
            model.addAttribute("company", company);
            model.addAttribute("requests", requests);
            
            return "company/dashboard";
        } catch (Exception e) {
            log.error("Error loading company dashboard", e);
            model.addAttribute("error", "Lỗi khi tải dashboard: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/profile")
    @Transactional(readOnly = true)
    public String profile(Model model) {
        try {
            Company company = companyService.getCurrentCompany()
                .orElseThrow(() -> new RuntimeException("Company not found"));
            
            // Force initialize all associations
            if (company.getUser() != null) {
                company.getUser().getEmail(); // Force initialization
                company.getUser().getFullName(); // Force initialization
            }
            
            // Fetch report periods for the company
            List<ReportPeriod> reportPeriods = companyService.getMyReportPeriods();
            log.debug("Found {} report periods for company", reportPeriods.size());
            
            // Force initialize periods to avoid lazy loading issues
            for (ReportPeriod rp : reportPeriods) {
                try {
                    if (rp.getPeriod() != null) {
                        rp.getPeriod().getName(); // Force initialization
                    }
                } catch (Exception e) {
                    log.warn("Error initializing report period {}: {}", rp.getId(), e.getMessage());
                }
            }
            
            model.addAttribute("company", company);
            model.addAttribute("reportPeriods", reportPeriods);
            return "company/profile";
        } catch (Exception e) {
            log.error("Error loading company profile", e);
            // Add empty company to avoid template errors
            Company emptyCompany = new Company();
            model.addAttribute("company", emptyCompany);
            model.addAttribute("reportPeriods", List.of());
            model.addAttribute("error", "Lỗi khi tải thông tin công ty: " + 
                (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
            return "company/profile";
        }
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute Company company,
                               RedirectAttributes redirectAttributes) {
        try {
            companyService.updateCompanyProfile(company);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật thông tin công ty!");
        } catch (Exception e) {
            log.error("Error updating company profile", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/company/profile";
    }

    @GetMapping("/student-requests")
    @Transactional(readOnly = true)
    public String studentRequests(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) String status,
                                 Model model) {
        try {
            Company company = companyService.getCurrentCompany()
                .orElseThrow(() -> new RuntimeException("Company not found"));
            log.debug("Loading student requests for company ID: {}", company.getId());
            
            org.springframework.data.domain.Pageable pageable = 
                org.springframework.data.domain.PageRequest.of(page, size);
            InternshipRegistration.RegistrationStatus statusEnum = null;
            if (status != null && !status.isEmpty()) {
                try {
                    statusEnum = InternshipRegistration.RegistrationStatus.valueOf(status.toUpperCase());
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid status value: {}", status);
                    // Invalid status, ignore
                }
            }
            
            org.springframework.data.domain.Page<InternshipRegistration> requests = 
                companyService.getStudentRequests(keyword, statusEnum, pageable);
            
            log.debug("Found {} student requests (page {})", requests.getTotalElements(), page);
            
            model.addAttribute("requests", requests);
            model.addAttribute("keyword", keyword != null ? keyword : "");
            model.addAttribute("status", status != null ? status : "");
            return "company/student-requests";
        } catch (Exception e) {
            log.error("Error loading student requests page", e);
            log.error("Stack trace:", e);
            
            model.addAttribute("error", "Lỗi khi tải danh sách đơn đăng ký: " + 
                (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
            model.addAttribute("requests", org.springframework.data.domain.Page.empty());
            model.addAttribute("keyword", keyword != null ? keyword : "");
            model.addAttribute("status", status != null ? status : "");
            return "company/student-requests";
        }
    }

    @PostMapping("/approve-registration/{registrationId}")
    public String approveRegistration(@PathVariable Long registrationId,
                                     @RequestParam Boolean approve,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) String status,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     RedirectAttributes redirectAttributes) {
        try {
            companyService.approveRegistration(registrationId, approve);
            redirectAttributes.addFlashAttribute("success", 
                approve ? "Đã chấp nhận đơn đăng ký!" : "Đã từ chối đơn đăng ký!");
        } catch (Exception e) {
            log.error("Error approving registration", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        StringBuilder redirect = new StringBuilder("redirect:/company/student-requests?page=").append(page).append("&size=").append(size);
        if (keyword != null && !keyword.isEmpty()) {
            redirect.append("&keyword=").append(keyword);
        }
        if (status != null && !status.isEmpty()) {
            redirect.append("&status=").append(status);
        }
        return redirect.toString();
    }

    @GetMapping("/evaluate/{studentId}")
    public String evaluateForm(@PathVariable Long studentId, Model model) {
        model.addAttribute("studentId", studentId);
        return "company/evaluate";
    }

    @PostMapping("/evaluate/{studentId}")
    public String submitEvaluation(@PathVariable Long studentId,
                                  @RequestParam Double score,
                                  @RequestParam(required = false) String comment,
                                  @RequestParam(required = false) Double skillScore,
                                  @RequestParam(required = false) Double attitudeScore,
                                  @RequestParam(required = false) Double workResultScore,
                                  RedirectAttributes redirectAttributes) {
        try {
            companyService.evaluateStudent(studentId, score, comment,
                skillScore, attitudeScore, workResultScore);
            redirectAttributes.addFlashAttribute("success", "Đã đánh giá sinh viên thành công!");
        } catch (Exception e) {
            log.error("Error evaluating student", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/company/student-requests";
    }

    @GetMapping("/report-periods")
    @Transactional(readOnly = true)
    public String reportPeriods(@RequestParam(required = false) Long periodId,
                                Model model) {
        try {
            Company company = companyService.getCurrentCompany()
                .orElseThrow(() -> new RuntimeException("Company not found"));
            log.debug("Loading report periods page for company ID: {}", company.getId());
            
            // Fetch periods that company is assigned to
            List<InternshipPeriod> periods = periodRepository.findByCompany(company);
            log.debug("Found {} periods assigned to company", periods.size());
            
            // Force initialize periods to avoid lazy loading issues
            for (InternshipPeriod period : periods) {
                try {
                    period.getName(); // Force initialization
                    period.getStartDate(); // Force initialization
                    period.getEndDate(); // Force initialization
                    if (period.getLecturer() != null) {
                        period.getLecturer().getId(); // Force initialization
                    }
                } catch (Exception e) {
                    log.warn("Error initializing period {}: {}", period.getId(), e.getMessage());
                }
            }
            
            // Fetch report periods - filter by period if specified
            List<ReportPeriod> reportPeriods;
            if (periodId != null && periodId > 0) {
                reportPeriods = companyService.getReportPeriodsByPeriod(periodId);
                log.debug("Filtered to {} report periods for period ID: {}", reportPeriods.size(), periodId);
            } else {
                reportPeriods = companyService.getMyReportPeriods();
                log.debug("Successfully loaded {} report periods", reportPeriods.size());
            }
            
            model.addAttribute("reportPeriods", reportPeriods != null ? reportPeriods : List.of());
            model.addAttribute("periods", periods != null ? periods : List.of());
            model.addAttribute("selectedPeriodId", periodId != null ? periodId : 0L);
            model.addAttribute("reportPeriod", new ReportPeriod());
            
            log.debug("Successfully prepared model for report periods page");
            return "company/report-periods";
        } catch (Exception e) {
            log.error("Error loading report periods page", e);
            // Log full stack trace for debugging
            log.error("Stack trace:", e);
            
            model.addAttribute("error", "Lỗi khi tải trang quản lý đợt báo cáo: " + 
                (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
            model.addAttribute("reportPeriods", List.of());
            model.addAttribute("periods", List.of());
            model.addAttribute("selectedPeriodId", 0L);
            model.addAttribute("reportPeriod", new ReportPeriod());
            return "company/report-periods";
        }
    }

    @GetMapping("/report-periods/{reportPeriodId}/reports")
    @Transactional(readOnly = true)
    public String viewReportPeriodReports(@PathVariable Long reportPeriodId,
                                         Model model) {
        try {
            // Verify company exists and has access
            companyService.getCurrentCompany()
                .orElseThrow(() -> new RuntimeException("Company not found"));
            
            ReportPeriod reportPeriod = companyService.getMyReportPeriods().stream()
                .filter(rp -> rp.getId().equals(reportPeriodId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Report period not found"));
            
            List<Report> reports = companyService.getReportsByReportPeriod(reportPeriodId);
            log.debug("Found {} reports for report period ID: {}", reports.size(), reportPeriodId);
            
            model.addAttribute("reportPeriod", reportPeriod);
            model.addAttribute("reports", reports);
            
            return "company/report-period-detail";
        } catch (Exception e) {
            log.error("Error loading report period detail", e);
            model.addAttribute("error", "Lỗi khi tải chi tiết đợt báo cáo: " + 
                (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
            return "redirect:/company/report-periods";
        }
    }

    @PostMapping("/reports/{reportId}/score")
    public String scoreReport(@PathVariable Long reportId,
                             @RequestParam Double score,
                             RedirectAttributes redirectAttributes) {
        try {
            Report report = companyService.scoreReport(reportId, score);
            redirectAttributes.addFlashAttribute("success", "Đã chấm điểm thành công!");
            
            // Redirect back to report period detail page
            if (report.getReportPeriod() != null && report.getReportPeriod().getId() != null) {
                return "redirect:/company/report-periods/" + report.getReportPeriod().getId() + "/reports";
            }
            return "redirect:/company/report-periods";
        } catch (Exception e) {
            log.error("Error scoring report", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/company/report-periods";
        }
    }

    @PostMapping("/report-periods")
    public String createReportPeriod(@RequestParam Long periodId,
                                    @ModelAttribute ReportPeriod reportPeriod,
                                    RedirectAttributes redirectAttributes) {
        try {
            companyService.createReportPeriod(periodId, reportPeriod);
            redirectAttributes.addFlashAttribute("success", "Đã tạo đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error creating report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/company/report-periods";
    }

    @PostMapping("/report-periods/{reportPeriodId}/update")
    public String updateReportPeriod(@PathVariable Long reportPeriodId,
                                    @ModelAttribute ReportPeriod reportPeriod,
                                    RedirectAttributes redirectAttributes) {
        try {
            companyService.updateReportPeriod(reportPeriodId, reportPeriod);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error updating report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/company/report-periods";
    }

    @PostMapping("/report-periods/{reportPeriodId}/delete")
    public String deleteReportPeriod(@PathVariable Long reportPeriodId,
                                    RedirectAttributes redirectAttributes) {
        try {
            companyService.deleteReportPeriod(reportPeriodId);
            redirectAttributes.addFlashAttribute("success", "Đã xóa đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error deleting report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/company/report-periods";
    }
}

