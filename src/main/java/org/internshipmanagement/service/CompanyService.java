package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final InternshipRegistrationRepository registrationRepository;
    private final EvaluationRepository evaluationRepository;
    private final StudentRepository studentRepository;
    private final ReportPeriodRepository reportPeriodRepository;
    private final ReportRepository reportRepository;
    private final InternshipPeriodRepository periodRepository;
    private final UserService userService;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public Optional<Company> getCurrentCompany() {
        Optional<Company> companyOpt = userService.getCurrentUser()
            .flatMap(user -> companyRepository.findByUserWithJoins(user));
        
        // Force initialize user to avoid lazy loading issues
        companyOpt.ifPresent(company -> {
            if (company.getUser() != null) {
                company.getUser().getEmail(); // Force initialization
            }
        });
        
        return companyOpt;
    }

    @Transactional
    public Company updateCompanyProfile(Company company) {
        Company existingCompany = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        existingCompany.setName(company.getName());
        existingCompany.setIndustry(company.getIndustry());
        existingCompany.setAddress(company.getAddress());
        existingCompany.setPhone(company.getPhone());
        existingCompany.setEmail(company.getEmail());
        existingCompany.setWebsite(company.getWebsite());
        existingCompany.setContactPerson(company.getContactPerson());
        existingCompany.setDescription(company.getDescription());
        
        if (existingCompany.getApprovalStatus() == Company.ApprovalStatus.APPROVED) {
            existingCompany.setApprovalStatus(Company.ApprovalStatus.PENDING);
        }

        return companyRepository.save(existingCompany);
    }

    @Transactional(readOnly = true)
    public List<InternshipRegistration> getStudentRequests() {
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        List<InternshipRegistration> requests = registrationRepository.findByCompanyWithJoins(company);
        
        // Force initialize all lazy associations to avoid lazy loading issues
        requests.forEach(request -> {
            if (request.getStudent() != null) {
                request.getStudent().getStudentCode(); // Force initialization
                if (request.getStudent().getUser() != null) {
                    request.getStudent().getUser().getEmail(); // Force initialization
                    request.getStudent().getUser().getFullName(); // Force initialization
                }
            }
            // Force initialize period and company if needed
            if (request.getPeriod() != null) {
                request.getPeriod().getName(); // Force initialization
            }
            if (request.getCompany() != null) {
                request.getCompany().getName(); // Force initialization
            }
        });
        
        return requests;
    }

    @Transactional(readOnly = true)
    public Page<InternshipRegistration> getStudentRequests(String keyword, InternshipRegistration.RegistrationStatus status, Pageable pageable) {
        try {
            Company company = getCurrentCompany()
                .orElseThrow(() -> new RuntimeException("Company not found"));
            log.debug("Fetching student requests for company ID: {} with keyword: {}, status: {}", 
                company.getId(), keyword, status);
            
            Page<InternshipRegistration> page = registrationRepository.findByCompanyWithFilter(company, keyword, status, pageable);
            log.debug("Found {} total student requests", page.getTotalElements());
            
            // Force initialize all lazy associations to avoid LazyInitializationException
            for (InternshipRegistration request : page.getContent()) {
                try {
                    // Initialize student
                    if (request.getStudent() != null) {
                        Student student = request.getStudent();
                        student.getStudentCode(); // Force initialization
                        if (student.getUser() != null) {
                            student.getUser().getEmail(); // Force initialization
                            student.getUser().getFullName(); // Force initialization
                        }
                    }
                    // Initialize period
                    if (request.getPeriod() != null) {
                        InternshipPeriod period = request.getPeriod();
                        period.getName(); // Force initialization
                        period.getStartDate(); // Force initialization
                        period.getEndDate(); // Force initialization
                        if (period.getLecturer() != null) {
                            period.getLecturer().getId(); // Force initialization
                        }
                    }
                    // Initialize company
                    if (request.getCompany() != null) {
                        Company reqCompany = request.getCompany();
                        reqCompany.getName(); // Force initialization
                    }
                    // Initialize basic fields
                    request.getId(); // Force initialization
                    request.getStatus(); // Force initialization
                    request.getCompanyApproved(); // Force initialization
                } catch (Exception e) {
                    log.warn("Error initializing registration {}: {}", request.getId(), e.getMessage());
                }
            }
            
            return page;
        } catch (Exception e) {
            log.error("Error fetching student requests", e);
            throw new RuntimeException("Lỗi khi tải danh sách đơn đăng ký: " + e.getMessage(), e);
        }
    }

    @Transactional
    public InternshipRegistration approveRegistration(Long registrationId, Boolean approve) {
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        InternshipRegistration registration = registrationRepository.findById(registrationId)
            .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        // Verify that this registration belongs to the current company
        if (!registration.getCompany().getId().equals(company.getId())) {
            throw new RuntimeException("This registration does not belong to your company");
        }
        
        String oldStatus = registration.getStatus().name();
        registration.setCompanyApproved(approve);
        if (approve) {
            registration.setStatus(InternshipRegistration.RegistrationStatus.APPROVED);
        } else {
            registration.setStatus(InternshipRegistration.RegistrationStatus.REJECTED);
        }

        InternshipRegistration saved = registrationRepository.save(registration);
        
        // Audit log
        auditLogService.logActionWithValues(
            approve ? AuditLog.Action.REGISTRATION_APPROVED : AuditLog.Action.REGISTRATION_REJECTED,
            "InternshipRegistration",
            registration.getId(),
            registration.getStudent().getUser().getName(),
            (approve ? "Công ty phê duyệt" : "Công ty từ chối") + " đơn đăng ký thực tập",
            oldStatus,
            registration.getStatus().name()
        );
        
        // Notification to student
        String notifTitle = approve ? "✅ Đơn đăng ký được duyệt" : "❌ Đơn đăng ký bị từ chối";
        String notifMessage = approve 
            ? "Đơn đăng ký thực tập của bạn tại " + company.getName() + " đã được công ty phê duyệt. Vui lòng chờ admin phê duyệt cuối cùng."
            : "Đơn đăng ký thực tập của bạn tại " + company.getName() + " đã bị công ty từ chối.";
        
        notificationService.createNotification(
            registration.getStudent().getUser(),
            approve ? Notification.NotificationType.REGISTRATION_APPROVED : Notification.NotificationType.REGISTRATION_REJECTED,
            notifTitle,
            notifMessage,
            "/student/dashboard",
            "InternshipRegistration",
            registration.getId(),
            approve ? Notification.Priority.HIGH : Notification.Priority.NORMAL
        );
        
        return saved;
    }

    @Transactional
    public Evaluation evaluateStudent(Long studentId, Double score, String comment,
                                     Double skillScore, Double attitudeScore, Double workResultScore) {
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));

        // Get active registration for this student
        InternshipRegistration activeRegistration = registrationRepository.findByStudent(student).stream()
            .filter(r -> r.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED
                      && r.getCompany().getId().equals(company.getId()))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Student does not have an active registration with your company"));

        // Check if evaluation already exists for this student and company
        List<Evaluation> existingEvaluations = evaluationRepository.findByStudent(student).stream()
            .filter(e -> e.getEvaluatorType() == Evaluation.EvaluatorType.COMPANY 
                      && e.getCompany() != null 
                      && e.getCompany().getId().equals(company.getId()))
            .toList();

        Evaluation evaluation;
        boolean isNew = existingEvaluations.isEmpty();
        Double oldScore = null;
        
        if (!isNew) {
            // Update existing evaluation
            evaluation = existingEvaluations.get(0);
            oldScore = evaluation.getScore();
        } else {
            // Create new evaluation
            evaluation = new Evaluation();
            evaluation.setStudent(student);
            evaluation.setEvaluatorType(Evaluation.EvaluatorType.COMPANY);
            evaluation.setCompany(company);
            evaluation.setRegistration(activeRegistration);
        }

        evaluation.setScore(score);
        evaluation.setComment(comment);
        evaluation.setSkillScore(skillScore);
        evaluation.setAttitudeScore(attitudeScore);
        evaluation.setWorkResultScore(workResultScore);

        Evaluation saved = evaluationRepository.save(evaluation);
        
        // Audit log
        auditLogService.logActionWithValues(
            isNew ? AuditLog.Action.EVALUATION_CREATED : AuditLog.Action.EVALUATION_UPDATED,
            "Evaluation",
            saved.getId(),
            student.getUser().getName(),
            "Công ty " + company.getName() + (isNew ? " đánh giá" : " cập nhật đánh giá") + " sinh viên",
            oldScore != null ? oldScore.toString() : null,
            score.toString()
        );
        
        // Notification to student
        notificationService.createNotification(
            student.getUser(),
            Notification.NotificationType.EVALUATION_RECEIVED,
            "⭐ Nhận được đánh giá từ công ty",
            "Bạn đã nhận được đánh giá từ " + company.getName() + " với điểm số: " + score + "/10",
            "/student/evaluation",
            "Evaluation",
            saved.getId(),
            Notification.Priority.NORMAL
        );
        
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ReportPeriod> getMyReportPeriods() {
        try {
            Company company = getCurrentCompany()
                .orElseThrow(() -> new RuntimeException("Company not found"));
            log.debug("Fetching report periods for company ID: {}", company.getId());
            
            // Get report periods created by this company
            List<ReportPeriod> companyReportPeriods = reportPeriodRepository.findByCompanyWithJoins(company);
            log.debug("Found {} company-created report periods", companyReportPeriods.size());
            
            // Get report periods from internship periods where students registered with this company
            List<InternshipRegistration> registrations = registrationRepository.findByCompany(company);
            List<InternshipPeriod> periods = registrations.stream()
                .map(InternshipRegistration::getPeriod)
                .filter(p -> p != null)
                .distinct()
                .toList();
            
            List<ReportPeriod> periodReportPeriods = new java.util.ArrayList<>();
            for (InternshipPeriod period : periods) {
                List<ReportPeriod> rps = reportPeriodRepository.findByPeriod(period);
                if (rps != null) {
                    periodReportPeriods.addAll(rps);
                }
            }
            log.debug("Found {} period-based report periods", periodReportPeriods.size());
            
            // Combine and remove duplicates
            List<ReportPeriod> reportPeriods = new java.util.ArrayList<>();
            reportPeriods.addAll(companyReportPeriods);
            reportPeriods.addAll(periodReportPeriods);
            reportPeriods = reportPeriods.stream()
                .distinct()
                .toList();
            
            log.debug("Total {} unique report periods", reportPeriods.size());
            
            // Force initialize all lazy-loaded associations to avoid LazyInitializationException
            for (ReportPeriod rp : reportPeriods) {
                try {
                    // Initialize period
                    if (rp.getPeriod() != null) {
                        InternshipPeriod period = rp.getPeriod();
                        period.getName(); // Force initialization
                        period.getStartDate(); // Force initialization
                        period.getEndDate(); // Force initialization
                        
                        // Initialize period.lecturer
                        if (period.getLecturer() != null) {
                            Lecturer lecturer = period.getLecturer();
                            lecturer.getId(); // Force initialization
                            lecturer.getLecturerCode(); // Force initialization
                            // Initialize lecturer.user if needed
                            if (lecturer.getUser() != null) {
                                lecturer.getUser().getEmail(); // Force initialization
                            }
                        }
                    }
                    
                    // Initialize company
                    if (rp.getCompany() != null) {
                        Company rpCompany = rp.getCompany();
                        rpCompany.getId(); // Force initialization
                        rpCompany.getName(); // Force initialization
                    }
                    
                    // Initialize basic fields
                    rp.getId(); // Force initialization
                    rp.getName(); // Force initialization
                    rp.getSequenceNumber(); // Force initialization
                    rp.getReportType(); // Force initialization
                    rp.getSubmissionStart(); // Force initialization
                    rp.getSubmissionEnd(); // Force initialization
                    rp.getActive(); // Force initialization
                    
                } catch (Exception e) {
                    log.warn("Error initializing report period {}: {}", rp.getId(), e.getMessage());
                }
            }
            
            log.debug("Successfully initialized {} report periods", reportPeriods.size());
            return reportPeriods;
        } catch (Exception e) {
            log.error("Error fetching report periods", e);
            throw new RuntimeException("Lỗi khi tải danh sách đợt báo cáo: " + e.getMessage(), e);
        }
    }

    public List<ReportPeriod> getReportPeriodsByPeriod(Long periodId) {
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        InternshipPeriod period = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        List<ReportPeriod> reportPeriods = reportPeriodRepository.findByPeriod(period);
        // Chỉ trả về các đợt báo cáo của công ty này
        return reportPeriods.stream()
            .filter(rp -> rp.getCompany() != null && rp.getCompany().getId().equals(company.getId()))
            .collect(java.util.stream.Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Report> getReportsByReportPeriod(Long reportPeriodId) {
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        ReportPeriod reportPeriod = reportPeriodRepository.findById(reportPeriodId)
            .orElseThrow(() -> new RuntimeException("Report period not found"));
        
        // Kiểm tra quyền truy cập
        // Company có quyền xem nếu:
        // 1. Report period do công ty tạo, HOẶC
        // 2. Report period thuộc internship period mà công ty có sinh viên đăng ký
        boolean hasAccess = false;
        
        if (reportPeriod.getCompany() != null && reportPeriod.getCompany().getId().equals(company.getId())) {
            hasAccess = true; // Company created this report period
        } else if (reportPeriod.getPeriod() != null) {
            // Check if company has students in this internship period
            List<InternshipRegistration> registrations = registrationRepository.findByCompany(company);
            hasAccess = registrations.stream()
                .anyMatch(r -> r.getPeriod() != null && r.getPeriod().getId().equals(reportPeriod.getPeriod().getId()));
        }
        
        if (!hasAccess) {
            throw new RuntimeException("Bạn không có quyền xem báo cáo của đợt này");
        }
        
        // Lấy tất cả các báo cáo của đợt này
        List<Report> allReports = reportRepository.findByReportPeriodWithJoins(reportPeriod);
        
        // Lọc chỉ lấy báo cáo của sinh viên đã được công ty chấp nhận
        return allReports.stream()
            .filter(report -> {
                if (report.getRegistration() == null) {
                    return false;
                }
                InternshipRegistration registration = report.getRegistration();
                return registration.getCompany() != null && 
                       registration.getCompany().getId().equals(company.getId()) &&
                       registration.getCompanyApproved() != null && 
                       registration.getCompanyApproved() == true;
            })
            .collect(java.util.stream.Collectors.toList());
    }

    @Transactional
    public Report scoreReport(Long reportId, Double score) {
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        Report report = reportRepository.findById(reportId)
            .orElseThrow(() -> new RuntimeException("Report not found"));
        
        // Kiểm tra quyền: Công ty chỉ chấm điểm sinh viên mình chấp nhận
        if (report.getRegistration() == null || 
            report.getRegistration().getCompany() == null ||
            !report.getRegistration().getCompany().getId().equals(company.getId())) {
            throw new RuntimeException("Bạn không có quyền chấm điểm báo cáo này");
        }
        
        // Validate score
        if (score < 0 || score > 10) {
            throw new RuntimeException("Điểm phải từ 0 đến 10");
        }
        
        Double oldScore = report.getCompanyScore();
        report.setCompanyScore(score);
        report.setStatus(Report.ReportStatus.REVIEWED);
        
        Report saved = reportRepository.save(report);
        
        // Audit log
        auditLogService.logActionWithValues(
            AuditLog.Action.REPORT_SCORED_BY_COMPANY,
            "Report",
            report.getId(),
            report.getTitle(),
            "Công ty " + company.getName() + " chấm điểm báo cáo",
            oldScore != null ? oldScore.toString() : null,
            score.toString()
        );
        
        // Notification to student
        notificationService.createNotification(
            report.getStudent().getUser(),
            Notification.NotificationType.REPORT_SCORED,
            "📊 Báo cáo được chấm điểm",
            "Báo cáo \"" + report.getTitle() + "\" đã được công ty " + company.getName() + " chấm điểm: " + score + "/10",
            "/student/upload-report",
            "Report",
            report.getId(),
            Notification.Priority.NORMAL
        );
        
        return saved;
    }

    @Transactional
    public ReportPeriod createReportPeriod(Long periodId, ReportPeriod reportPeriod) {
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        InternshipPeriod period = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));

        // Kiểm tra xem company có được chỉ định cho period này không
        boolean isCompanyAssigned = registrationRepository.findByCompany(company).stream()
            .anyMatch(reg -> reg.getPeriod().getId().equals(period.getId()));
        
        if (!isCompanyAssigned) {
            throw new RuntimeException("Bạn không được chỉ định cho đợt thực tập này");
        }

        // Check if sequence number already exists for this company and period
        Optional<ReportPeriod> existing = reportPeriodRepository
            .findByPeriodAndCompanyAndSequenceNumber(period, company, reportPeriod.getSequenceNumber());
        if (existing.isPresent()) {
            throw new RuntimeException("Đợt báo cáo với số thứ tự " + reportPeriod.getSequenceNumber() + " đã tồn tại");
        }

        reportPeriod.setPeriod(period);
        reportPeriod.setCompany(company);
        reportPeriod.setLecturer(null);
        
        return reportPeriodRepository.save(reportPeriod);
    }

    @Transactional
    public ReportPeriod updateReportPeriod(Long reportPeriodId, ReportPeriod reportPeriod) {
        ReportPeriod existing = reportPeriodRepository.findById(reportPeriodId)
            .orElseThrow(() -> new RuntimeException("Report period not found"));
        
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        // Check if company owns this report period
        if (existing.getCompany() == null || !existing.getCompany().getId().equals(company.getId())) {
            throw new RuntimeException("Bạn không có quyền chỉnh sửa đợt báo cáo này");
        }

        existing.setName(reportPeriod.getName());
        existing.setSequenceNumber(reportPeriod.getSequenceNumber());
        existing.setReportType(reportPeriod.getReportType());
        existing.setSubmissionStart(reportPeriod.getSubmissionStart());
        existing.setSubmissionEnd(reportPeriod.getSubmissionEnd());
        existing.setDescription(reportPeriod.getDescription());
        existing.setActive(reportPeriod.getActive());

        return reportPeriodRepository.save(existing);
    }

    @Transactional
    public void deleteReportPeriod(Long reportPeriodId) {
        ReportPeriod reportPeriod = reportPeriodRepository.findById(reportPeriodId)
            .orElseThrow(() -> new RuntimeException("Report period not found"));
        
        Company company = getCurrentCompany()
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        if (reportPeriod.getCompany() == null || !reportPeriod.getCompany().getId().equals(company.getId())) {
            throw new RuntimeException("Bạn không có quyền xóa đợt báo cáo này");
        }

        reportPeriodRepository.delete(reportPeriod);
    }
}

