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
public class AdminService {

    private final CompanyRepository companyRepository;
    private final InternshipPeriodRepository periodRepository;
    private final StudentRepository studentRepository;
    private final InternshipRegistrationRepository registrationRepository;
    private final EvaluationRepository evaluationRepository;
    private final LecturerRepository lecturerRepository;
    private final ReportRepository reportRepository;
    private final UserService userService;
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public Optional<Admin> getCurrentAdmin() {
        return userService.getCurrentUser()
            .flatMap(user -> adminRepository.findByUser(user));
    }

    public Page<Company> getPendingCompanies(Pageable pageable) {
        return companyRepository.findByApprovalStatus(
            Company.ApprovalStatus.PENDING, pageable);
    }

    @Transactional
    public Company approveCompany(Long companyId, Boolean approve) {
        Company company = companyRepository.findById(companyId)
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        String oldStatus = company.getApprovalStatus().name();
        company.setApprovalStatus(approve 
            ? Company.ApprovalStatus.APPROVED 
            : Company.ApprovalStatus.REJECTED);
        
        // If approved and company doesn't have a user (created by lecturer), create one
        if (approve && company.getUser() == null) {
            User newUser = new User();
            newUser.setEmail(company.getEmail() != null ? company.getEmail() : 
                            company.getName().toLowerCase().replaceAll("\\s+", "") + "@company.temp");
            newUser.setName(company.getName());
            newUser.setRole(User.Role.COMPANY);
            // Note: Password will need to be set by company via email verification or admin
            User savedUser = userRepository.save(newUser);
            company.setUser(savedUser);
            
            log.info("Created user account for company: {} with email: {}", 
                    company.getName(), savedUser.getEmail());
        }
        
        Company saved = companyRepository.save(company);
        
        // Audit log
        auditLogService.logActionWithValues(
            approve ? AuditLog.Action.COMPANY_APPROVED : AuditLog.Action.COMPANY_REJECTED,
            "Company",
            company.getId(),
            company.getName(),
            (approve ? "Admin phê duyệt" : "Admin từ chối") + " công ty",
            oldStatus,
            company.getApprovalStatus().name()
        );
        
        // Notification to company
        if (company.getUser() != null) {
            String notifTitle = approve ? "✅ Công ty được phê duyệt" : "❌ Công ty bị từ chối";
            String notifMessage = approve 
                ? "Công ty " + company.getName() + " đã được phê duyệt. Bạn có thể bắt đầu nhận đơn đăng ký thực tập."
                : "Công ty " + company.getName() + " đã bị từ chối. Vui lòng liên hệ admin để biết thêm chi tiết.";
            
            notificationService.createNotification(
                company.getUser(),
                approve ? Notification.NotificationType.COMPANY_APPROVED : Notification.NotificationType.COMPANY_REJECTED,
                notifTitle,
                notifMessage,
                "/company/dashboard",
                "Company",
                company.getId(),
                approve ? Notification.Priority.HIGH : Notification.Priority.NORMAL
            );
        }
        
        // Notification to lecturer who created the company
        if (approve && company.getLecturer() != null && company.getLecturer().getUser() != null) {
            notificationService.createNotification(
                company.getLecturer().getUser(),
                Notification.NotificationType.COMPANY_APPROVED,
                "✅ Công ty đã được phê duyệt",
                "Công ty " + company.getName() + " mà bạn đề xuất đã được admin phê duyệt.",
                "/lecturer/companies",
                "Company",
                company.getId(),
                Notification.Priority.NORMAL
            );
        }
        
        return saved;
    }

    public List<InternshipPeriod> getAllPeriods() {
        return periodRepository.findAll();
    }

    @Transactional
    public InternshipPeriod createPeriod(InternshipPeriod period) {
        // Deactivate all other periods
        if (period.getActive()) {
            periodRepository.findAll().forEach(p -> {
                if (p.getActive()) {
                    p.setActive(false);
                    periodRepository.save(p);
                }
            });
        }
        return periodRepository.save(period);
    }

    @Transactional
    public InternshipPeriod updatePeriod(Long periodId, InternshipPeriod period) {
        InternshipPeriod existing = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        
        existing.setName(period.getName());
        existing.setStartDate(period.getStartDate());
        existing.setEndDate(period.getEndDate());
        existing.setRegistrationStart(period.getRegistrationStart());
        existing.setRegistrationEnd(period.getRegistrationEnd());
        existing.setReportDeadline(period.getReportDeadline());
        existing.setDescription(period.getDescription());
        existing.setActive(period.getActive());
        existing.setLecturer(period.getLecturer());

        if (period.getActive()) {
            periodRepository.findAll().forEach(p -> {
                if (!p.getId().equals(periodId) && p.getActive()) {
                    p.setActive(false);
                    periodRepository.save(p);
                }
            });
        }

        return periodRepository.save(existing);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<InternshipRegistration> getAllRegistrations() {
        return registrationRepository.findAll();
    }

    public Page<InternshipRegistration> getAllRegistrations(String keyword, Long periodId, Long companyId, 
                                                           InternshipRegistration.RegistrationStatus status, 
                                                           Pageable pageable) {
        return registrationRepository.findAllWithFilter(keyword, periodId, companyId, status, pageable);
    }

    public List<Evaluation> getAllEvaluations() {
        return evaluationRepository.findAll();
    }

    public Page<Evaluation> getAllEvaluations(String keyword, Long periodId, Long companyId, 
                                             Evaluation.EvaluatorType evaluatorType, 
                                             Pageable pageable) {
        return evaluationRepository.findAllWithFilter(keyword, periodId, companyId, evaluatorType, pageable);
    }

    public List<org.internshipmanagement.dto.StudentScoreDTO> getStudentScores(Long periodId, Long companyId) {
        // Get all approved registrations
        List<InternshipRegistration> registrations = registrationRepository.findAll().stream()
            .filter(reg -> reg.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
            .filter(reg -> {
                if (periodId != null && (reg.getPeriod() == null || !reg.getPeriod().getId().equals(periodId))) {
                    return false;
                }
                if (companyId != null && (reg.getCompany() == null || !reg.getCompany().getId().equals(companyId))) {
                    return false;
                }
                return true;
            })
            .collect(java.util.stream.Collectors.toList());

        // Get all reports to calculate average scores from report scores
        List<Report> allReports = reportRepository.findAll();
        java.util.Map<Long, List<Report>> studentReportsMap = allReports.stream()
            .filter(r -> r.getStudent() != null && r.getStudent().getId() != null)
            .collect(java.util.stream.Collectors.groupingBy(r -> r.getStudent().getId()));

        // Group registrations by student (only keep one per student)
        java.util.Map<Long, InternshipRegistration> studentRegistrationMap = new java.util.HashMap<>();
        for (InternshipRegistration reg : registrations) {
            if (reg.getStudent() != null && reg.getStudent().getId() != null) {
                studentRegistrationMap.putIfAbsent(reg.getStudent().getId(), reg);
            }
        }

        // Build DTOs
        List<org.internshipmanagement.dto.StudentScoreDTO> scores = new java.util.ArrayList<>();
        for (InternshipRegistration reg : studentRegistrationMap.values()) {
            Student student = reg.getStudent();
            if (student == null) continue;

            // Get all reports for this student
            List<Report> studentReports = studentReportsMap.getOrDefault(student.getId(), java.util.List.of());
            
            // Calculate average lecturer score and company score from all reports
            Double avgLecturerScore = null;
            Double avgCompanyScore = null;
            
            if (!studentReports.isEmpty()) {
                // Calculate average lecturer score
                java.util.List<Double> lecturerScores = studentReports.stream()
                    .map(Report::getLecturerScore)
                    .filter(score -> score != null)
                    .collect(java.util.stream.Collectors.toList());
                
                if (!lecturerScores.isEmpty()) {
                    avgLecturerScore = lecturerScores.stream()
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);
                }
                
                // Calculate average company score
                java.util.List<Double> companyScores = studentReports.stream()
                    .map(Report::getCompanyScore)
                    .filter(score -> score != null)
                    .collect(java.util.stream.Collectors.toList());
                
                if (!companyScores.isEmpty()) {
                    avgCompanyScore = companyScores.stream()
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);
                }
            }

            org.internshipmanagement.dto.StudentScoreDTO dto = new org.internshipmanagement.dto.StudentScoreDTO();
            dto.setStudentId(student.getId());
            dto.setStudentCode(student.getStudentCode());
            dto.setFullName(student.getUser() != null ? student.getUser().getFullName() : null);
            dto.setClassName(student.getClassName());
            dto.setCompanyName(reg.getCompany() != null ? reg.getCompany().getName() : null);
            dto.setPeriodName(reg.getPeriod() != null ? reg.getPeriod().getName() : null);
            dto.setLecturerScore(avgLecturerScore);
            dto.setCompanyScore(avgCompanyScore);
            dto.calculateAverageAndGrade();
            
            scores.add(dto);
        }

        return scores;
    }

    @Transactional
    public void deletePeriod(Long periodId) {
        InternshipPeriod period = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        
        // Check if period has any registrations
        List<InternshipRegistration> registrations = registrationRepository.findByPeriod(period);
        if (!registrations.isEmpty()) {
            throw new RuntimeException("Cannot delete period with existing registrations");
        }
        
        periodRepository.delete(period);
    }

    @Transactional
    public Admin updateAdminProfile(Admin admin) {
        Admin existingAdmin = getCurrentAdmin()
            .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        existingAdmin.setDepartment(admin.getDepartment());
        
        return adminRepository.save(existingAdmin);
    }

    @Transactional
    public InternshipPeriod assignLecturer(Long periodId, Long lecturerId) {
        InternshipPeriod period = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        
        if (lecturerId != null) {
            Lecturer lecturer = lecturerRepository.findById(lecturerId)
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));
            period.setLecturer(lecturer);
        } else {
            period.setLecturer(null);
        }
        
        return periodRepository.save(period);
    }

    public List<InternshipRegistration> getPendingRegistrations() {
        return registrationRepository.findAll().stream()
            .filter(r -> r.getStatus() == InternshipRegistration.RegistrationStatus.PENDING 
                && !Boolean.TRUE.equals(r.getAdminApproved()))
            .toList();
    }

    public List<InternshipRegistration> getPendingRegistrationsByPeriod(Long periodId) {
        InternshipPeriod period = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        return registrationRepository.findByPeriodAndStatusAndAdminApproved(
            period, 
            InternshipRegistration.RegistrationStatus.PENDING, 
            false
        );
    }

    public Page<InternshipRegistration> getPendingRegistrationsByPeriod(Long periodId, String keyword, Pageable pageable) {
        InternshipPeriod period = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        return registrationRepository.findByPeriodAndStatusAndAdminApprovedWithFilter(
            period,
            InternshipRegistration.RegistrationStatus.PENDING,
            false,
            keyword,
            pageable
        );
    }

    public Page<InternshipPeriod> getAllPeriods(String keyword, Boolean active, Long lecturerId, Pageable pageable) {
        return periodRepository.findAllWithFilter(keyword, active, lecturerId, pageable);
    }

    public long getPendingRegistrationsCountByPeriod(Long periodId) {
        InternshipPeriod period = periodRepository.findById(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        return registrationRepository.countByPeriodAndStatusAndAdminApproved(
            period, 
            InternshipRegistration.RegistrationStatus.PENDING, 
            false
        );
    }

    @Transactional
    public InternshipRegistration approveRegistration(Long registrationId, Boolean approve) {
        InternshipRegistration registration = registrationRepository.findById(registrationId)
            .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        String oldStatus = registration.getStatus().name();
        registration.setAdminApproved(approve);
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
            (approve ? "Admin phê duyệt" : "Admin từ chối") + " đơn đăng ký thực tập",
            oldStatus,
            registration.getStatus().name()
        );
        
        // Notification to student
        String notifTitle = approve ? "✅ Đơn đăng ký được phê duyệt" : "❌ Đơn đăng ký bị từ chối";
        String notifMessage = approve 
            ? "Đơn đăng ký thực tập của bạn tại " + registration.getCompany().getName() + 
              " trong đợt " + registration.getPeriod().getName() + " đã được admin phê duyệt cuối cùng. Chúc mừng!"
            : "Đơn đăng ký thực tập của bạn tại " + registration.getCompany().getName() + 
              " đã bị admin từ chối.";
        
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
        
        // Notification to company
        if (registration.getCompany().getUser() != null) {
            notificationService.createNotification(
                registration.getCompany().getUser(),
                Notification.NotificationType.REGISTRATION_APPROVED,
                approve ? "✅ Đơn đăng ký được phê duyệt" : "❌ Đơn đăng ký bị từ chối",
                "Đơn đăng ký của sinh viên " + registration.getStudent().getUser().getName() + 
                    " đã được admin " + (approve ? "phê duyệt" : "từ chối") + ".",
                "/company/student-requests",
                "InternshipRegistration",
                registration.getId(),
                Notification.Priority.NORMAL
            );
        }
        
        return saved;
    }

    public List<Lecturer> getAllLecturers() {
        return lecturerRepository.findAll();
    }

    // Student Management
    public Page<Student> getAllStudents(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return studentRepository.findAllWithFilter(keyword, pageable);
        }
        return studentRepository.findAll(pageable);
    }

    @Transactional
    public Student updateStudent(Long studentId, Student student) {
        Student existing = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        existing.setStudentCode(student.getStudentCode());
        existing.setClassName(student.getClassName());
        existing.setPhone(student.getPhone());
        existing.setAddress(student.getAddress());
        
        // Handle lecturer assignment
        if (student.getLecturer() != null && student.getLecturer().getId() != null) {
            Lecturer lecturer = lecturerRepository.findById(student.getLecturer().getId())
                .orElse(null);
            existing.setLecturer(lecturer);
        } else {
            existing.setLecturer(null);
        }
        
        if (existing.getUser() != null) {
            existing.getUser().setName(student.getUser().getName());
            existing.getUser().setEmail(student.getUser().getEmail());
        }
        
        return studentRepository.save(existing);
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Check if student has registrations
        List<InternshipRegistration> registrations = registrationRepository.findByStudent(student);
        if (!registrations.isEmpty()) {
            throw new RuntimeException("Cannot delete student with existing registrations");
        }
        
        studentRepository.delete(student);
    }

    // Lecturer Management
    public Page<Lecturer> getAllLecturers(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return lecturerRepository.findAllWithFilter(keyword, pageable);
        }
        return lecturerRepository.findAll(pageable);
    }

    @Transactional
    public Lecturer updateLecturer(Long lecturerId, Lecturer lecturer) {
        Lecturer existing = lecturerRepository.findById(lecturerId)
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        existing.setLecturerCode(lecturer.getLecturerCode());
        existing.setPhone(lecturer.getPhone());
        existing.setDepartment(lecturer.getDepartment());
        
        if (existing.getUser() != null) {
            existing.getUser().setName(lecturer.getUser().getName());
            existing.getUser().setEmail(lecturer.getUser().getEmail());
        }
        
        return lecturerRepository.save(existing);
    }

    @Transactional
    public void deleteLecturer(Long lecturerId) {
        Lecturer lecturer = lecturerRepository.findById(lecturerId)
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        // Check if lecturer has students or companies
        if (!lecturer.getStudents().isEmpty() || !lecturer.getCompanies().isEmpty()) {
            throw new RuntimeException("Cannot delete lecturer with assigned students or companies");
        }
        
        lecturerRepository.delete(lecturer);
    }

    // Company Management
    public Page<Company> getAllCompanies(String keyword, Company.ApprovalStatus status, Pageable pageable) {
        if (status != null) {
            if (keyword != null && !keyword.trim().isEmpty()) {
                return companyRepository.searchApprovedCompanies(status, keyword, pageable);
            }
            return companyRepository.findByApprovalStatus(status, pageable);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            return companyRepository.findAllWithFilter(keyword, pageable);
        }
        return companyRepository.findAll(pageable);
    }

    @Transactional
    public Company updateCompany(Long companyId, Company company) {
        Company existing = companyRepository.findById(companyId)
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        existing.setName(company.getName());
        existing.setIndustry(company.getIndustry());
        existing.setAddress(company.getAddress());
        existing.setPhone(company.getPhone());
        existing.setEmail(company.getEmail());
        existing.setWebsite(company.getWebsite());
        existing.setContactPerson(company.getContactPerson());
        existing.setDescription(company.getDescription());
        existing.setApprovalStatus(company.getApprovalStatus());
        
        // Handle lecturer assignment
        if (company.getLecturer() != null && company.getLecturer().getId() != null) {
            Lecturer lecturer = lecturerRepository.findById(company.getLecturer().getId())
                .orElse(null);
            existing.setLecturer(lecturer);
        } else {
            existing.setLecturer(null);
        }
        
        return companyRepository.save(existing);
    }

    @Transactional
    public void deleteCompany(Long companyId) {
        Company company = companyRepository.findById(companyId)
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        // Check if company has registrations
        List<InternshipRegistration> registrations = registrationRepository.findByCompany(company);
        if (!registrations.isEmpty()) {
            throw new RuntimeException("Cannot delete company with existing registrations");
        }
        
        companyRepository.delete(company);
    }
}

