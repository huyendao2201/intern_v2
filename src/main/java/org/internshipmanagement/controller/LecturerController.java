package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.service.LecturerService;
import org.internshipmanagement.repository.InternshipPeriodRepository;
import org.internshipmanagement.repository.InternshipRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/lecturer")
@RequiredArgsConstructor
@Slf4j
public class LecturerController {

    private final LecturerService lecturerService;
    private final InternshipPeriodRepository periodRepository;
    private final InternshipRegistrationRepository registrationRepository;

    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public String dashboard(Model model) {
        try {
            Lecturer lecturer = lecturerService.getCurrentLecturer()
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));
            
            log.debug("Loading dashboard for lecturer: {}", lecturer.getId());
            
            List<Student> students = lecturerService.getMyStudents();
            log.debug("Found {} students for lecturer", students.size());
            
            // Map student to their current company (from approved registration)
            Map<Long, Company> studentCompanyMap = new HashMap<>();
            // Map student to their current internship period (from approved registration, or from assigned periods)
            Map<Long, InternshipPeriod> studentPeriodMap = new HashMap<>();
            
            // Get all periods assigned to this lecturer
            List<InternshipPeriod> assignedPeriods = periodRepository.findByLecturerWithJoins(lecturer);
            
            students.forEach(student -> {
                try {
                    // First, try to get from approved registration
                    Optional<InternshipRegistration> approvedReg = registrationRepository.findByStudentWithJoins(student).stream()
                        .filter(r -> r.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
                        .findFirst();
                    
                    if (approvedReg.isPresent()) {
                        InternshipRegistration reg = approvedReg.get();
                        Company company = reg.getCompany();
                        if (company != null) {
                            // Force initialize company.user and company.name to avoid lazy loading issues
                            company.getName(); // Access name field
                            if (company.getUser() != null) {
                                company.getUser().getEmail();
                                company.getUser().getFullName();
                            }
                            studentCompanyMap.put(student.getId(), company);
                        }
                        InternshipPeriod period = reg.getPeriod();
                        if (period != null) {
                            // Force initialize period.lecturer and period.name to avoid lazy loading issues
                            period.getName(); // Access name field
                            if (period.getLecturer() != null) {
                                period.getLecturer().getId();
                            }
                            studentPeriodMap.put(student.getId(), period);
                        }
                    } else {
                        // If no approved registration, try to find period from assigned periods
                        // Check if student has any registration (even pending) for assigned periods
                        for (InternshipPeriod period : assignedPeriods) {
                            Optional<InternshipRegistration> anyReg = registrationRepository.findByStudentWithJoins(student).stream()
                                .filter(r -> r.getPeriod() != null && r.getPeriod().getId().equals(period.getId()))
                                .findFirst();
                            
                            if (anyReg.isPresent()) {
                                // Force initialize period.lecturer and period.name to avoid lazy loading issues
                                period.getName(); // Access name field
                                if (period.getLecturer() != null) {
                                    period.getLecturer().getId();
                                }
                                studentPeriodMap.put(student.getId(), period);
                                // Also set company if available
                                Company company = anyReg.get().getCompany();
                                if (company != null) {
                                    // Force initialize company.user and company.name to avoid lazy loading issues
                                    company.getName(); // Access name field
                                    if (company.getUser() != null) {
                                        company.getUser().getEmail();
                                        company.getUser().getFullName();
                                    }
                                    studentCompanyMap.put(student.getId(), company);
                                }
                                break;
                            }
                        }
                        
                        // If still no period found, use the first active assigned period
                        if (!studentPeriodMap.containsKey(student.getId())) {
                            assignedPeriods.stream()
                                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                                .findFirst()
                                .ifPresent(period -> {
                                    // Force initialize period.lecturer and period.name to avoid lazy loading issues
                                    period.getName(); // Access name field
                                    if (period.getLecturer() != null) {
                                        period.getLecturer().getId();
                                    }
                                    studentPeriodMap.put(student.getId(), period);
                                });
                        }
                    }
                } catch (Exception e) {
                    log.debug("Error loading company/period for student {}: {}", student.getId(), e.getMessage());
                }
            });
            
            List<Company> companies = lecturerService.getMyCompanies();
            log.debug("Found {} companies for lecturer", companies.size());
            
            model.addAttribute("lecturer", lecturer);
            model.addAttribute("students", students);
            model.addAttribute("companies", companies);
            model.addAttribute("studentCompanyMap", studentCompanyMap);
            model.addAttribute("studentPeriodMap", studentPeriodMap);
            
            return "lecturer/dashboard";
        } catch (Exception e) {
            log.error("Error loading lecturer dashboard", e);
            model.addAttribute("error", "Lỗi khi tải dashboard: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/company-form")
    public String companyForm(Model model) {
        model.addAttribute("company", new Company());
        return "lecturer/company-form";
    }

    @PostMapping("/company-form")
    public String submitCompanyForm(@ModelAttribute Company company,
                                   RedirectAttributes redirectAttributes) {
        try {
            lecturerService.createCompany(company);
            redirectAttributes.addFlashAttribute("success", "Đã gửi thông tin công ty. Đang chờ duyệt.");
        } catch (Exception e) {
            log.error("Error creating company", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/lecturer/dashboard";
    }

    @GetMapping("/student-list")
    public String studentList(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(required = false) String keyword,
                             Model model) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        org.springframework.data.domain.Page<Student> students = lecturerService.getMyStudents(keyword, pageable);
        
        model.addAttribute("students", students);
        model.addAttribute("keyword", keyword);
        return "lecturer/student-list";
    }

    @GetMapping("/evaluate/{studentId}")
    public String evaluateForm(@PathVariable Long studentId, Model model) {
        model.addAttribute("studentId", studentId);
        return "lecturer/evaluate";
    }

    @PostMapping("/evaluate/{studentId}")
    public String submitEvaluation(@PathVariable Long studentId,
                                  @RequestParam Double score,
                                  @RequestParam(required = false) String comment,
                                  @RequestParam(required = false) Double skillScore,
                                  @RequestParam(required = false) Double attitudeScore,
                                  @RequestParam(required = false) Double workResultScore,
                                  @RequestParam(required = false) String keyword,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  RedirectAttributes redirectAttributes) {
        try {
            lecturerService.evaluateStudent(studentId, score, comment,
                skillScore, attitudeScore, workResultScore);
            redirectAttributes.addFlashAttribute("success", "Đã chấm điểm thành công!");
        } catch (Exception e) {
            log.error("Error evaluating student", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        StringBuilder redirect = new StringBuilder("redirect:/lecturer/student-list?page=").append(page).append("&size=").append(size);
        if (keyword != null && !keyword.isEmpty()) {
            redirect.append("&keyword=").append(keyword);
        }
        return redirect.toString();
    }

    @GetMapping("/report-periods")
    public String reportPeriods(Model model) {
        Lecturer lecturer = lecturerService.getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        List<ReportPeriod> reportPeriods = lecturerService.getMyReportPeriods();
        // Chỉ hiển thị các đợt thực tập mà giảng viên được chỉ định
        List<InternshipPeriod> periods = periodRepository.findByLecturerWithJoins(lecturer);
        
        model.addAttribute("reportPeriods", reportPeriods);
        model.addAttribute("periods", periods);
        model.addAttribute("reportPeriod", new ReportPeriod());
        return "lecturer/report-periods";
    }

    @PostMapping("/report-periods")
    public String createReportPeriod(@RequestParam Long periodId,
                                    @ModelAttribute ReportPeriod reportPeriod,
                                    RedirectAttributes redirectAttributes) {
        try {
            lecturerService.createReportPeriod(periodId, reportPeriod);
            redirectAttributes.addFlashAttribute("success", "Đã tạo đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error creating report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/lecturer/report-periods";
    }

    @PostMapping("/report-periods/{reportPeriodId}/update")
    public String updateReportPeriod(@PathVariable Long reportPeriodId,
                                    @ModelAttribute ReportPeriod reportPeriod,
                                    RedirectAttributes redirectAttributes) {
        try {
            lecturerService.updateReportPeriod(reportPeriodId, reportPeriod);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error updating report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/lecturer/report-periods";
    }

    @PostMapping("/report-periods/{reportPeriodId}/delete")
    public String deleteReportPeriod(@PathVariable Long reportPeriodId,
                                    RedirectAttributes redirectAttributes) {
        try {
            lecturerService.deleteReportPeriod(reportPeriodId);
            redirectAttributes.addFlashAttribute("success", "Đã xóa đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error deleting report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/lecturer/report-periods";
    }

    @GetMapping("/report-periods/{reportPeriodId}/reports")
    @Transactional(readOnly = true)
    public String viewReportPeriodReports(@PathVariable Long reportPeriodId,
                                         Model model) {
        try {
            // Verify lecturer exists and has access
            lecturerService.getCurrentLecturer()
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));
            
            ReportPeriod reportPeriod = lecturerService.getMyReportPeriods().stream()
                .filter(rp -> rp.getId().equals(reportPeriodId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Report period not found"));
            
            List<Report> reports = lecturerService.getReportsByReportPeriod(reportPeriodId);
            log.debug("Found {} reports for report period ID: {}", reports.size(), reportPeriodId);
            
            model.addAttribute("reportPeriod", reportPeriod);
            model.addAttribute("reports", reports);
            
            return "lecturer/report-period-detail";
        } catch (Exception e) {
            log.error("Error loading report period detail", e);
            model.addAttribute("error", "Lỗi khi tải chi tiết đợt báo cáo: " + 
                (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
            return "redirect:/lecturer/report-periods";
        }
    }

    @PostMapping("/reports/{reportId}/score")
    public String scoreReport(@PathVariable Long reportId,
                             @RequestParam Double score,
                             RedirectAttributes redirectAttributes) {
        try {
            Report report = lecturerService.scoreReport(reportId, score);
            redirectAttributes.addFlashAttribute("success", "Đã chấm điểm thành công!");
            
            // Redirect back to report period detail page
            if (report.getReportPeriod() != null && report.getReportPeriod().getId() != null) {
                return "redirect:/lecturer/report-periods/" + report.getReportPeriod().getId() + "/reports";
            }
            return "redirect:/lecturer/report-periods";
        } catch (Exception e) {
            log.error("Error scoring report", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/lecturer/report-periods";
        }
    }

    @GetMapping("/periods")
    public String periods(Model model) {
        Lecturer lecturer = lecturerService.getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        // Lấy danh sách các đợt thực tập mà giảng viên được chỉ định
        List<InternshipPeriod> periods = periodRepository.findByLecturerWithJoins(lecturer);
        
        model.addAttribute("periods", periods);
        return "lecturer/periods";
    }

    @GetMapping("/periods/{periodId}")
    @Transactional(readOnly = true)
    public String periodDetail(@PathVariable Long periodId, Model model) {
        try {
            Lecturer lecturer = lecturerService.getCurrentLecturer()
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));
            
            InternshipPeriod period = periodRepository.findByIdWithLecturer(periodId)
                .orElseThrow(() -> new RuntimeException("Period not found"));
            
            // Kiểm tra quyền truy cập
            if (period.getLecturer() == null || !period.getLecturer().getId().equals(lecturer.getId())) {
                model.addAttribute("error", "Bạn không có quyền truy cập đợt thực tập này");
                return "error";
            }
            
            // Lấy danh sách sinh viên của đợt này
            List<Student> students = lecturerService.getStudentsByPeriod(periodId);
            
            // Lấy danh sách đợt báo cáo của đợt này
            List<ReportPeriod> reportPeriods = lecturerService.getReportPeriodsByPeriod(periodId);
            
            // Map student to their company
            Map<Long, Company> studentCompanyMap = new HashMap<>();
            students.forEach(student -> {
                try {
                    registrationRepository.findByStudentWithJoins(student).stream()
                        .filter(r -> r.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED
                                  && r.getPeriod() != null 
                                  && r.getPeriod().getId() != null
                                  && r.getPeriod().getId().equals(periodId))
                        .findFirst()
                        .ifPresent(reg -> {
                            Company company = reg.getCompany();
                            if (company != null && student.getId() != null) {
                                // Force initialize company.user and company.name to avoid lazy loading issues
                                company.getName(); // Access name field
                                if (company.getUser() != null) {
                                    company.getUser().getEmail();
                                    company.getUser().getFullName();
                                }
                                studentCompanyMap.put(student.getId(), company);
                            }
                        });
                } catch (Exception e) {
                    log.debug("Error loading company for student {}: {}", student.getId(), e.getMessage());
                }
            });
            
            model.addAttribute("period", period);
            model.addAttribute("students", students);
            model.addAttribute("reportPeriods", reportPeriods);
            model.addAttribute("studentCompanyMap", studentCompanyMap);
            model.addAttribute("reportPeriod", new ReportPeriod());
            
            return "lecturer/period-detail";
        } catch (Exception e) {
            log.error("Error loading period detail", e);
            model.addAttribute("error", "Lỗi: " + e.getMessage());
            return "error";
        }
    }

    @PostMapping("/periods/{periodId}/report-periods")
    public String createReportPeriodForPeriod(@PathVariable Long periodId,
                                             @ModelAttribute ReportPeriod reportPeriod,
                                             RedirectAttributes redirectAttributes) {
        try {
            lecturerService.createReportPeriod(periodId, reportPeriod);
            redirectAttributes.addFlashAttribute("success", "Đã tạo đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error creating report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/lecturer/periods/" + periodId;
    }

    @PostMapping("/periods/{periodId}/report-periods/{reportPeriodId}/update")
    public String updateReportPeriodForPeriod(@PathVariable Long periodId,
                                             @PathVariable Long reportPeriodId,
                                             @ModelAttribute ReportPeriod reportPeriod,
                                             RedirectAttributes redirectAttributes) {
        try {
            lecturerService.updateReportPeriod(reportPeriodId, reportPeriod);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error updating report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/lecturer/periods/" + periodId;
    }

    @PostMapping("/periods/{periodId}/report-periods/{reportPeriodId}/delete")
    public String deleteReportPeriodForPeriod(@PathVariable Long periodId,
                                             @PathVariable Long reportPeriodId,
                                             RedirectAttributes redirectAttributes) {
        try {
            lecturerService.deleteReportPeriod(reportPeriodId);
            redirectAttributes.addFlashAttribute("success", "Đã xóa đợt báo cáo thành công!");
        } catch (Exception e) {
            log.error("Error deleting report period", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/lecturer/periods/" + periodId;
    }
}

