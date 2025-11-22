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
        
        registration.setCompanyApproved(approve);
        if (approve) {
            registration.setStatus(InternshipRegistration.RegistrationStatus.APPROVED);
        } else {
            registration.setStatus(InternshipRegistration.RegistrationStatus.REJECTED);
        }

        return registrationRepository.save(registration);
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
        if (!existingEvaluations.isEmpty()) {
            // Update existing evaluation
            evaluation = existingEvaluations.get(0);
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

        return evaluationRepository.save(evaluation);
    }

    @Transactional(readOnly = true)
    public List<ReportPeriod> getMyReportPeriods() {
        try {
            Company company = getCurrentCompany()
                .orElseThrow(() -> new RuntimeException("Company not found"));
            log.debug("Fetching report periods for company ID: {}", company.getId());
            
            List<ReportPeriod> reportPeriods = reportPeriodRepository.findByCompanyWithJoins(company);
            log.debug("Found {} report periods", reportPeriods.size());
            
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
        if (reportPeriod.getCompany() == null || !reportPeriod.getCompany().getId().equals(company.getId())) {
            throw new RuntimeException("Bạn không có quyền xem báo cáo của đợt này");
        }
        
        // Lấy tất cả các báo cáo của đợt này, nhưng chỉ của sinh viên đã được công ty chấp nhận
        List<Report> allReports = reportRepository.findByReportPeriodWithJoins(reportPeriod);
        
        // Lọc chỉ lấy báo cáo của sinh viên đã được công ty chấp nhận trong đợt thực tập này
        return allReports.stream()
            .filter(report -> {
                if (report.getRegistration() == null) {
                    return false;
                }
                InternshipRegistration registration = report.getRegistration();
                return registration.getCompany() != null && 
                       registration.getCompany().getId().equals(company.getId()) &&
                       registration.getCompanyApproved() != null && 
                       registration.getCompanyApproved() == true &&
                       registration.getPeriod() != null &&
                       registration.getPeriod().getId().equals(reportPeriod.getPeriod().getId());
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
        
        report.setCompanyScore(score);
        report.setStatus(Report.ReportStatus.REVIEWED);
        
        return reportRepository.save(report);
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

