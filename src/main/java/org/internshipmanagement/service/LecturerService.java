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
import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class LecturerService {

    private final LecturerRepository lecturerRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final InternshipProgressRepository progressRepository;
    private final EvaluationRepository evaluationRepository;
    private final ReportPeriodRepository reportPeriodRepository;
    private final InternshipPeriodRepository periodRepository;
    private final InternshipRegistrationRepository registrationRepository;
    private final ReportRepository reportRepository;
    private final UserService userService;

    public Optional<Lecturer> getCurrentLecturer() {
        Optional<Lecturer> lecturerOpt = userService.getCurrentUser()
            .flatMap(user -> lecturerRepository.findByUserWithJoins(user));
        
        // Force initialize user to avoid lazy loading issues
        lecturerOpt.ifPresent(lecturer -> {
            if (lecturer.getUser() != null) {
                lecturer.getUser().getEmail(); // Force initialization
            }
        });
        
        return lecturerOpt;
    }

    public List<Student> getMyStudents() {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        List<Student> students = studentRepository.findByLecturerWithUser(lecturer);
        // Force initialize user to avoid lazy loading issues
        students.forEach(student -> {
            if (student.getUser() != null) {
                student.getUser().getEmail(); // Force initialization
            }
        });
        return students;
    }

    public Page<Student> getMyStudents(String keyword, Pageable pageable) {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        return studentRepository.findByLecturerWithFilter(lecturer, keyword, pageable);
    }

    @Transactional
    public Company createCompany(Company company) {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        company.setLecturer(lecturer);
        company.setApprovalStatus(Company.ApprovalStatus.PENDING);
        return companyRepository.save(company);
    }

    public List<Company> getMyCompanies() {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        List<Company> companies = companyRepository.findByLecturerWithUser(lecturer);
        // Force initialize user to avoid lazy loading issues
        companies.forEach(company -> {
            if (company.getUser() != null) {
                company.getUser().getEmail(); // Force initialization
            }
        });
        return companies;
    }

    @Transactional
    public Evaluation evaluateStudent(Long studentId, Double score, String comment,
                                     Double skillScore, Double attitudeScore, Double workResultScore) {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));

        // Get active registration for this student
        InternshipRegistration activeRegistration = registrationRepository.findByStudent(student).stream()
            .filter(r -> r.getStatus() == InternshipRegistration.RegistrationStatus.APPROVED)
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Student does not have an active registration"));

        // Check if evaluation already exists for this student and lecturer
        List<Evaluation> existingEvaluations = evaluationRepository.findByStudent(student).stream()
            .filter(e -> e.getEvaluatorType() == Evaluation.EvaluatorType.LECTURER 
                      && e.getLecturer() != null 
                      && e.getLecturer().getId().equals(lecturer.getId()))
            .toList();

        Evaluation evaluation;
        if (!existingEvaluations.isEmpty()) {
            // Update existing evaluation
            evaluation = existingEvaluations.get(0);
        } else {
            // Create new evaluation
            evaluation = new Evaluation();
            evaluation.setStudent(student);
            evaluation.setEvaluatorType(Evaluation.EvaluatorType.LECTURER);
            evaluation.setLecturer(lecturer);
            evaluation.setRegistration(activeRegistration);
        }

        evaluation.setScore(score);
        evaluation.setComment(comment);
        evaluation.setSkillScore(skillScore);
        evaluation.setAttitudeScore(attitudeScore);
        evaluation.setWorkResultScore(workResultScore);

        return evaluationRepository.save(evaluation);
    }

    public List<ReportPeriod> getMyReportPeriods() {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        // Chỉ lấy các đợt báo cáo thuộc về các đợt thực tập mà giảng viên được chỉ định
        List<InternshipPeriod> assignedPeriods = periodRepository.findByLecturerWithJoins(lecturer);
        return reportPeriodRepository.findByPeriodsWithJoins(assignedPeriods);
    }

    public List<ReportPeriod> getReportPeriodsByPeriod(Long periodId) {
        InternshipPeriod period = periodRepository.findByIdWithLecturer(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        return reportPeriodRepository.findByPeriodWithJoins(period);
    }

    public List<Student> getStudentsByPeriod(Long periodId) {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        InternshipPeriod period = periodRepository.findByIdWithLecturer(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));
        
        // Kiểm tra xem giảng viên có được chỉ định cho đợt thực tập này không
        if (period.getLecturer() == null || !period.getLecturer().getId().equals(lecturer.getId())) {
            throw new RuntimeException("Bạn không được chỉ định cho đợt thực tập này");
        }
        
        // Lấy các đăng ký đã được duyệt của đợt thực tập này
        // Chỉ cần status = APPROVED, không cần check adminApproved
        List<InternshipRegistration> registrations = registrationRepository
            .findByPeriodAndStatusWithJoins(period, InternshipRegistration.RegistrationStatus.APPROVED);
        
        log.debug("Found {} registrations for period {}", registrations.size(), periodId);
        
        // Lấy TẤT CẢ sinh viên đã đăng ký APPROVED vào period này (không filter theo lecturer)
        // Vì giảng viên phụ trách period sẽ quản lý tất cả sinh viên trong period đó
        Set<Long> studentIds = new LinkedHashSet<>();
        List<Student> students = registrations.stream()
            .map(InternshipRegistration::getStudent)
            .filter(s -> s != null && s.getId() != null && studentIds.add(s.getId())) // Distinct by ID
            .toList();
        
        log.debug("Found {} students for period {}", students.size(), periodId);
        
        // Force initialize student.user và student.lecturer để tránh lazy loading exception
        students.forEach(student -> {
            if (student.getUser() != null) {
                student.getUser().getEmail(); // Force initialization
                student.getUser().getFullName(); // Force initialization
            }
            if (student.getLecturer() != null) {
                student.getLecturer().getId(); // Force initialization
            }
        });
        
        return students;
    }

    @Transactional
    public ReportPeriod createReportPeriod(Long periodId, ReportPeriod reportPeriod) {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        InternshipPeriod period = periodRepository.findByIdWithLecturer(periodId)
            .orElseThrow(() -> new RuntimeException("Period not found"));

        // Kiểm tra xem giảng viên có được chỉ định cho đợt thực tập này không
        if (period.getLecturer() == null || !period.getLecturer().getId().equals(lecturer.getId())) {
            throw new RuntimeException("Bạn không được chỉ định cho đợt thực tập này. Chỉ giảng viên được chỉ định mới có thể tạo đợt báo cáo.");
        }

        // Check if sequence number already exists
        Optional<ReportPeriod> existing = reportPeriodRepository
            .findByPeriodAndSequenceNumber(period, reportPeriod.getSequenceNumber());
        if (existing.isPresent()) {
            throw new RuntimeException("Đợt báo cáo với số thứ tự " + reportPeriod.getSequenceNumber() + " đã tồn tại");
        }

        reportPeriod.setPeriod(period);
        reportPeriod.setLecturer(lecturer);
        reportPeriod.setCompany(null);
        
        return reportPeriodRepository.save(reportPeriod);
    }

    @Transactional
    public ReportPeriod updateReportPeriod(Long reportPeriodId, ReportPeriod reportPeriod) {
        ReportPeriod existing = reportPeriodRepository.findByIdWithJoins(reportPeriodId)
            .orElseThrow(() -> new RuntimeException("Report period not found"));
        
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        // Kiểm tra xem giảng viên có được chỉ định cho đợt thực tập của đợt báo cáo này không
        if (existing.getPeriod() == null || existing.getPeriod().getLecturer() == null 
            || !existing.getPeriod().getLecturer().getId().equals(lecturer.getId())) {
            throw new RuntimeException("Bạn không có quyền chỉnh sửa đợt báo cáo này. Chỉ giảng viên được chỉ định mới có thể chỉnh sửa.");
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
        ReportPeriod reportPeriod = reportPeriodRepository.findByIdWithJoins(reportPeriodId)
            .orElseThrow(() -> new RuntimeException("Report period not found"));
        
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        // Kiểm tra xem giảng viên có được chỉ định cho đợt thực tập của đợt báo cáo này không
        if (reportPeriod.getPeriod() == null || reportPeriod.getPeriod().getLecturer() == null 
            || !reportPeriod.getPeriod().getLecturer().getId().equals(lecturer.getId())) {
            throw new RuntimeException("Bạn không có quyền xóa đợt báo cáo này. Chỉ giảng viên được chỉ định mới có thể xóa.");
        }

        reportPeriodRepository.delete(reportPeriod);
    }

    @Transactional(readOnly = true)
    public List<Report> getReportsByReportPeriod(Long reportPeriodId) {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        ReportPeriod reportPeriod = reportPeriodRepository.findByIdWithJoins(reportPeriodId)
            .orElseThrow(() -> new RuntimeException("Report period not found"));
        
        // Kiểm tra xem giảng viên có được chỉ định cho đợt thực tập của đợt báo cáo này không
        if (reportPeriod.getPeriod() == null || reportPeriod.getPeriod().getLecturer() == null 
            || !reportPeriod.getPeriod().getLecturer().getId().equals(lecturer.getId())) {
            throw new RuntimeException("Bạn không có quyền xem đợt báo cáo này");
        }
        
        List<Report> reports = reportRepository.findByReportPeriodWithJoins(reportPeriod);
        
        // Force initialize lazy-loaded fields
        reports.forEach(report -> {
            if (report.getStudent() != null && report.getStudent().getUser() != null) {
                report.getStudent().getUser().getFullName();
            }
            if (report.getRegistration() != null && report.getRegistration().getCompany() != null) {
                report.getRegistration().getCompany().getName();
            }
        });
        
        return reports;
    }

    @Transactional
    public Report scoreReport(Long reportId, Double score) {
        Lecturer lecturer = getCurrentLecturer()
            .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        
        Report report = reportRepository.findById(reportId)
            .orElseThrow(() -> new RuntimeException("Report not found"));
        
        // Kiểm tra quyền: Giảng viên chỉ chấm điểm sinh viên mình phụ trách
        if (report.getStudent() == null || report.getStudent().getLecturer() == null
            || !report.getStudent().getLecturer().getId().equals(lecturer.getId())) {
            throw new RuntimeException("Bạn không có quyền chấm điểm báo cáo này");
        }
        
        // Validate score
        if (score < 0 || score > 10) {
            throw new RuntimeException("Điểm phải từ 0 đến 10");
        }
        
        report.setLecturerScore(score);
        report.setStatus(Report.ReportStatus.REVIEWED);
        
        return reportRepository.save(report);
    }
}

