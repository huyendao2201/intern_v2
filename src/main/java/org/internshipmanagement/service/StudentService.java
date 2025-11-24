package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final InternshipPeriodRepository periodRepository;
    private final InternshipRegistrationRepository registrationRepository;
    private final InternshipProgressRepository progressRepository;
    private final ReportRepository reportRepository;
    private final EvaluationRepository evaluationRepository;
    private final ReportPeriodRepository reportPeriodRepository;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    public Optional<Student> getCurrentStudent() {
        try {
            log.info("Getting current student...");
            Optional<User> currentUser = userService.getCurrentUser();
            log.info("Current user: {}", currentUser.isPresent() ? currentUser.get().getEmail() : "NONE");
            
            if (currentUser.isEmpty()) {
                log.warn("No current user found");
                return Optional.empty();
            }
            
            Optional<Student> student = studentRepository.findByUser(currentUser.get());
            log.info("Student found: {}", student.isPresent() ? "YES (ID: " + student.get().getId() + ")" : "NO");
            
            return student;
        } catch (Exception e) {
            log.error("Error in getCurrentStudent", e);
            throw e;
        }
    }

    public List<InternshipPeriod> getAvailablePeriods() {
        List<InternshipPeriod> allPeriods = periodRepository.findAll();
        log.debug("Total periods in database: {}", allPeriods.size());
        
        List<InternshipPeriod> availablePeriods = allPeriods.stream()
            .filter(p -> {
                boolean isActive = Boolean.TRUE.equals(p.getActive());
                log.debug("Period '{}': active={}, registrationStart={}, registrationEnd={}", 
                    p.getName(), isActive, p.getRegistrationStart(), p.getRegistrationEnd());
                return isActive;
            })
            .toList();
        
        log.info("Found {} active periods available for registration", availablePeriods.size());
        return availablePeriods;
    }

    public Page<Company> getApprovedCompanies(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return companyRepository.searchApprovedCompanies(
                Company.ApprovalStatus.APPROVED, keyword, pageable);
        }
        return companyRepository.findByApprovalStatus(
            Company.ApprovalStatus.APPROVED, pageable);
    }

    @Transactional
    public InternshipRegistration registerPeriod(Long periodId, Long companyId, String notes) {
        Student student = getCurrentStudent()
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        InternshipPeriod period = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Internship period not found"));
        
        Company company = companyRepository.findById(companyId)
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        if (company.getApprovalStatus() != Company.ApprovalStatus.APPROVED) {
            throw new RuntimeException("Company is not approved");
        }

        if (registrationRepository.existsByStudentAndPeriod(student, period)) {
            throw new RuntimeException("Already registered for this period");
        }

        InternshipRegistration registration = new InternshipRegistration();
        registration.setStudent(student);
        registration.setCompany(company);
        registration.setPeriod(period);
        registration.setNotes(notes);
        registration.setStatus(InternshipRegistration.RegistrationStatus.PENDING);
        registration.setAdminApproved(false); // Admin phải duyệt
        registration.setCompanyApproved(false); // Công ty có thể duyệt sau

        return registrationRepository.save(registration);
    }

    public List<InternshipRegistration> getMyRegistrations() {
        Student student = getCurrentStudent()
            .orElseThrow(() -> new RuntimeException("Student not found"));
        return registrationRepository.findByStudentWithJoins(student);
    }

    @Transactional(readOnly = true)
    public List<InternshipProgress> getMyProgress() {
        try {
            Student student = getCurrentStudent()
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            List<InternshipProgress> progress = progressRepository.findByStudent(student);
            if (progress == null) {
                return List.of();
            }
            
            // Force initialize lazy fields
            progress.forEach(p -> {
                p.getWeek();
                p.getProgressDate();
                p.getContent();
                p.getStatus();
            });
            
            return progress;
            
        } catch (Exception e) {
            log.error("Error getting my progress", e);
            return List.of();
        }
    }

    @Transactional(readOnly = true)
    public List<Report> getMyReports() {
        try {
            Student student = getCurrentStudent()
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            List<Report> reports = reportRepository.findByStudent(student);
            if (reports == null) {
                return List.of();
            }
            
            // Force initialize lazy fields
            reports.forEach(report -> {
                report.getTitle();
                report.getReportType();
                report.getStatus();
                report.getFileName();
                report.getScore();
                if (report.getReportPeriod() != null) {
                    report.getReportPeriod().getName();
                    report.getReportPeriod().getSequenceNumber();
                }
                if (report.getStudent() != null && report.getStudent().getUser() != null) {
                    report.getStudent().getUser().getFullName();
                }
            });
            
            return reports;
            
        } catch (Exception e) {
            log.error("Error getting my reports", e);
            return List.of();
        }
    }

    @Transactional(readOnly = true)
    public List<Evaluation> getMyEvaluations() {
        try {
            Student student = getCurrentStudent()
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            List<Evaluation> evaluations = evaluationRepository.findByStudent(student);
            if (evaluations == null) {
                return List.of();
            }
            
            // Force initialize lazy fields
            evaluations.forEach(e -> {
                e.getScore();
                e.getComment();
                e.getCreatedAt();
                e.getSkillScore();
                e.getAttitudeScore();
                e.getWorkResultScore();
                if (e.getCompany() != null) {
                    e.getCompany().getName();
                }
                if (e.getLecturer() != null && e.getLecturer().getUser() != null) {
                    e.getLecturer().getUser().getFullName();
                }
            });
            
            return evaluations;
            
        } catch (Exception e) {
            log.error("Error getting my evaluations", e);
            return List.of();
        }
    }

    public Optional<InternshipRegistration> getActiveRegistration() {
        Student student = getCurrentStudent()
            .orElseThrow(() -> new RuntimeException("Student not found"));
        return registrationRepository.findByStudentWithJoins(student).stream()
            .filter(r -> r.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
            .findFirst();
    }

    @Transactional
    public InternshipProgress addProgress(Integer week, LocalDate progressDate, String content, 
                                         org.springframework.web.multipart.MultipartFile file) {
        Student student = getCurrentStudent()
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        InternshipRegistration registration = getActiveRegistration()
            .orElseThrow(() -> new RuntimeException("No active registration found. Please register for an internship period first."));

        // Check if progress for this week already exists
        List<InternshipProgress> existingProgress = progressRepository.findByRegistrationAndWeek(registration, week);
        if (!existingProgress.isEmpty()) {
            throw new RuntimeException("Progress for week " + week + " already exists");
        }

        InternshipProgress progress = new InternshipProgress();
        progress.setStudent(student);
        progress.setRegistration(registration);
        progress.setWeek(week);
        progress.setProgressDate(progressDate);
        progress.setContent(content);
        progress.setStatus(InternshipProgress.ProgressStatus.PENDING);

        if (file != null && !file.isEmpty()) {
            String filePath = fileStorageService.storeFile(file, "progress");
            progress.setFilePath(filePath);
        }

        return progressRepository.save(progress);
    }

    @Transactional(readOnly = true)
    public List<ReportPeriod> getAvailableReportPeriods() {
        try {
            // Get all registrations (not just active one)
            List<InternshipRegistration> registrations = getMyRegistrations();
            if (registrations.isEmpty()) {
                log.debug("No registrations found");
                return List.of();
            }
            
            LocalDate now = LocalDate.now();
            
            // Get report periods from all internship periods
            List<ReportPeriod> allReportPeriods = new ArrayList<>();
            for (InternshipRegistration registration : registrations) {
                if (registration.getPeriod() != null) {
                    List<ReportPeriod> periods = reportPeriodRepository.findByPeriodAndActive(registration.getPeriod(), true);
                    if (periods != null) {
                        allReportPeriods.addAll(periods);
                    }
                }
            }
            
            // Also get report periods created by student's companies
            for (InternshipRegistration registration : registrations) {
                if (registration.getCompany() != null) {
                    List<ReportPeriod> companyPeriods = reportPeriodRepository.findByCompanyAndActive(registration.getCompany(), true);
                    if (companyPeriods != null) {
                        allReportPeriods.addAll(companyPeriods);
                    }
                }
            }
            
            // Remove duplicates and filter by submission date
            List<ReportPeriod> filtered = allReportPeriods.stream()
                .distinct()
                .filter(rp -> rp.getSubmissionStart() != null && rp.getSubmissionEnd() != null)
                .filter(rp -> !now.isBefore(rp.getSubmissionStart()) && !now.isAfter(rp.getSubmissionEnd()))
                .sorted((a, b) -> a.getSequenceNumber().compareTo(b.getSequenceNumber()))
                .toList();
            
            // Force initialize lazy fields
            filtered.forEach(rp -> {
                rp.getName();
                rp.getSequenceNumber();
                rp.getReportType();
                rp.getSubmissionStart();
                rp.getSubmissionEnd();
                if (rp.getPeriod() != null) {
                    rp.getPeriod().getName();
                }
            });
            
            return filtered;
            
        } catch (Exception e) {
            log.error("Error getting available report periods", e);
            return List.of();
        }
    }

    @Transactional(readOnly = true)
    public List<ReportPeriod> getAllReportPeriodsForMyPeriod() {
        try {
            Optional<InternshipRegistration> registrationOpt = getActiveRegistration();
            if (registrationOpt.isEmpty()) {
                return List.of();
            }
            
            InternshipRegistration registration = registrationOpt.get();
            if (registration.getPeriod() == null) {
                return List.of();
            }
            
            List<ReportPeriod> reportPeriods = reportPeriodRepository.findByPeriod(registration.getPeriod());
            if (reportPeriods == null) {
                return List.of();
            }
            
            List<ReportPeriod> sorted = reportPeriods.stream()
                .sorted((a, b) -> a.getSequenceNumber().compareTo(b.getSequenceNumber()))
                .toList();
            
            // Force initialize lazy fields
            sorted.forEach(rp -> {
                rp.getName();
                rp.getSequenceNumber();
                rp.getReportType();
                rp.getSubmissionStart();
                rp.getSubmissionEnd();
                rp.getActive();
                if (rp.getPeriod() != null) {
                    rp.getPeriod().getName();
                }
            });
            
            return sorted;
            
        } catch (Exception e) {
            log.error("Error getting all report periods", e);
            return List.of();
        }
    }

    /**
     * Tính tiến độ thực tập dựa trên số đợt báo cáo đã nộp
     * @return Số phần trăm tiến độ (0-100)
     */
    public Double calculateProgress() {
        Optional<InternshipRegistration> registrationOpt = getActiveRegistration();
        if (registrationOpt.isEmpty()) {
            return 0.0;
        }
        
        InternshipRegistration registration = registrationOpt.get();
        List<ReportPeriod> allPeriods = reportPeriodRepository.findByPeriodAndActive(registration.getPeriod(), true);
        
        if (allPeriods.isEmpty()) {
            return 0.0;
        }
        
        List<Report> submittedReports = reportRepository.findByRegistration(registration).stream()
            .filter(r -> r.getReportPeriod() != null)
            .toList();
        
        long submittedCount = submittedReports.stream()
            .map(r -> r.getReportPeriod().getId())
            .distinct()
            .count();
        
        return (double) submittedCount / allPeriods.size() * 100.0;
    }

    @Transactional
    public Report submitReport(Long reportPeriodId, String title, String description,
                              org.springframework.web.multipart.MultipartFile file) {
        Student student = getCurrentStudent()
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        ReportPeriod reportPeriod = reportPeriodRepository.findByIdWithJoins(reportPeriodId)
            .orElseThrow(() -> new RuntimeException("Report period not found"));

        // Find the registration that matches this report period
        List<InternshipRegistration> allRegistrations = getMyRegistrations();
        InternshipRegistration registration = null;
        
        // Check if report period belongs to any of student's internship periods
        if (reportPeriod.getPeriod() != null) {
            registration = allRegistrations.stream()
                .filter(r -> r.getPeriod() != null && r.getPeriod().getId().equals(reportPeriod.getPeriod().getId()))
                .findFirst()
                .orElse(null);
        }
        
        // Check if report period belongs to any of student's companies
        if (registration == null && reportPeriod.getCompany() != null) {
            registration = allRegistrations.stream()
                .filter(r -> r.getCompany() != null && r.getCompany().getId().equals(reportPeriod.getCompany().getId()))
                .findFirst()
                .orElse(null);
        }
        
        if (registration == null) {
            throw new RuntimeException("Đợt báo cáo không thuộc đợt thực tập của bạn");
        }

        // Check if submission is within allowed time
        LocalDate now = LocalDate.now();
        if (now.isBefore(reportPeriod.getSubmissionStart()) || now.isAfter(reportPeriod.getSubmissionEnd())) {
            throw new RuntimeException("Không trong thời gian nộp báo cáo cho đợt này");
        }

        // Check if student already submitted a report for this period
        List<Report> existingReports = reportRepository.findByRegistration(registration);
        boolean alreadySubmitted = existingReports.stream()
            .anyMatch(r -> r.getReportPeriod() != null && r.getReportPeriod().getId().equals(reportPeriodId));
        
        if (alreadySubmitted) {
            throw new RuntimeException("Bạn đã nộp báo cáo cho đợt này rồi");
        }

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is required");
        }

        Report report = new Report();
        report.setStudent(student);
        report.setRegistration(registration);
        report.setReportPeriod(reportPeriod);
        report.setReportType(reportPeriod.getReportType());
        report.setTitle(title);
        report.setDescription(description);
        report.setStatus(Report.ReportStatus.SUBMITTED);

        String filePath = fileStorageService.storeFile(file, "reports");
        report.setFilePath(filePath);
        report.setFileName(file.getOriginalFilename());

        return reportRepository.save(report);
    }

    /**
     * Lấy danh sách đợt báo cáo đang hoạt động mà sinh viên cần nộp
     */
    @Transactional(readOnly = true)
    public List<ReportPeriod> getActiveReportPeriods() {
        try {
            Student student = getCurrentStudent()
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            // Lấy đăng ký đã được duyệt của sinh viên
            List<InternshipRegistration> approvedRegistrations = registrationRepository.findByStudentWithJoins(student);
            if (approvedRegistrations == null || approvedRegistrations.isEmpty()) {
                log.debug("No approved registrations found for student");
                return List.of();
            }
            
            approvedRegistrations = approvedRegistrations.stream()
                .filter(reg -> reg.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
                .toList();
            
            if (approvedRegistrations.isEmpty()) {
                log.debug("No APPROVED status registrations found");
                return List.of();
            }
            
            // Lấy các đợt thực tập mà sinh viên đã đăng ký
            List<InternshipPeriod> periods = approvedRegistrations.stream()
                .map(InternshipRegistration::getPeriod)
                .filter(period -> period != null)
                .distinct()
                .toList();
            
            if (periods.isEmpty()) {
                log.debug("No periods found from approved registrations");
                return List.of();
            }
            
            log.debug("Found {} periods for student", periods.size());
            
            // Lấy tất cả report periods đang hoạt động của các đợt thực tập đó
            List<ReportPeriod> reportPeriods = reportPeriodRepository.findByPeriodsWithJoins(periods);
            if (reportPeriods == null) {
                return List.of();
            }
            
            reportPeriods = reportPeriods.stream()
                .filter(rp -> Boolean.TRUE.equals(rp.getActive()))
                .toList();
            
            // Force initialize ALL lazy fields to prevent LazyInitializationException
            reportPeriods.forEach(rp -> {
                // Initialize basic fields
                rp.getName();
                rp.getSequenceNumber();
                rp.getReportType();
                rp.getSubmissionStart();
                rp.getSubmissionEnd();
                rp.getActive();
                
                // Initialize period
                if (rp.getPeriod() != null) {
                    rp.getPeriod().getName();
                    rp.getPeriod().getStartDate();
                    rp.getPeriod().getEndDate();
                }
                
                // Initialize lecturer
                if (rp.getLecturer() != null) {
                    rp.getLecturer().getId();
                    if (rp.getLecturer().getUser() != null) {
                        rp.getLecturer().getUser().getFullName();
                        rp.getLecturer().getUser().getEmail();
                    }
                }
                
                // Initialize company
                if (rp.getCompany() != null) {
                    rp.getCompany().getId();
                    rp.getCompany().getName();
                    if (rp.getCompany().getUser() != null) {
                        rp.getCompany().getUser().getFullName();
                        rp.getCompany().getUser().getEmail();
                    }
                }
            });
            
            log.debug("Returning {} active report periods", reportPeriods.size());
            return reportPeriods;
            
        } catch (Exception e) {
            log.error("Error getting active report periods", e);
            return List.of();
        }
    }
}

