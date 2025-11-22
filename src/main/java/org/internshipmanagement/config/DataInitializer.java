package org.internshipmanagement.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(2) // Chạy sau AdminInitializer
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final CompanyRepository companyRepository;
    private final InternshipPeriodRepository internshipPeriodRepository;
    private final InternshipRegistrationRepository internshipRegistrationRepository;
    private final ReportPeriodRepository reportPeriodRepository;
    private final ReportRepository reportRepository;
    private final EvaluationRepository evaluationRepository;
    private final InternshipProgressRepository internshipProgressRepository;

    @Value("${data.initialize:true}")
    private boolean initializeData;

    @Override
    @Transactional
    public void run(String... args) {
        if (!initializeData) {
            log.info("Data initialization is disabled");
            return;
        }

        log.info("Starting data initialization...");

        // Tạo Users và các profile tương ứng
        List<Lecturer> lecturers = createLecturers();
        List<Student> students = createStudents(lecturers);
        List<Company> companies = createCompanies(lecturers);
        
        // Tạo Internship Periods
        List<InternshipPeriod> periods = createInternshipPeriods();
        
        // Tạo Internship Registrations
        List<InternshipRegistration> registrations = createInternshipRegistrations(students, companies, periods);
        
        // Tạo Report Periods
        List<ReportPeriod> reportPeriods = createReportPeriods(periods, lecturers, companies);
        
        // Tạo Reports
        createReports(students, registrations, reportPeriods);
        
        // Tạo Evaluations
        createEvaluations(students, registrations, lecturers, companies);
        
        // Tạo Internship Progress
        createInternshipProgress(students, registrations);

        log.info("Data initialization completed successfully!");
    }

    private List<Lecturer> createLecturers() {
        log.info("Creating lecturers...");
        List<Lecturer> lecturers = new ArrayList<>();

        String[] lecturerData = {
            "GV005|Nguyễn Văn A|nguyenvana@nttu.edu.vn|0901234567|Khoa Công nghệ Thông tin",
            "GV002|Trần Thị B|tranthib@nttu.edu.vn|0902345678|Khoa Công nghệ Thông tin",
            "GV003|Lê Văn C|levanc@nttu.edu.vn|0903456789|Khoa Kỹ thuật",
            "GV004|Phạm Thị D|phamthid@nttu.edu.vn|0904567890|Khoa Quản trị Kinh doanh"
        };

        for (String data : lecturerData) {
            String[] parts = data.split("\\|");
            String code = parts[0];
            String name = parts[1];
            String email = parts[2];
            String phone = parts[3];
            String department = parts[4];

            if (userRepository.existsByEmail(email)) {
                log.info("Lecturer with email {} already exists, skipping...", email);
                Optional<User> existingUser = userRepository.findByEmail(email);
                if (existingUser.isPresent()) {
                    Optional<Lecturer> existingLecturer = lecturerRepository.findByUser(existingUser.get());
                    if (existingLecturer.isPresent()) {
                        lecturers.add(existingLecturer.get());
                    }
                }
                continue;
            }

            User user = new User();
            user.setEmail(email);
            user.setName(name);
            user.setRole(User.Role.LECTURER);
            user.setGoogleId("lecturer-" + code + "-" + System.currentTimeMillis());
            user = userRepository.save(user);

            Lecturer lecturer = new Lecturer();
            lecturer.setUser(user);
            lecturer.setLecturerCode(code);
            lecturer.setPhone(phone);
            lecturer.setDepartment(department);
            lecturer = lecturerRepository.save(lecturer);

            lecturers.add(lecturer);
            log.info("Created lecturer: {} ({})", name, code);
        }

        return lecturers;
    }

    private List<Student> createStudents(List<Lecturer> lecturers) {
        log.info("Creating students...");
        List<Student> students = new ArrayList<>();

        String[] studentData = {
            "2100003741|Nguyễn Văn Sinh|sinh1@student.nttu.edu.vn|0901111111|123 Đường ABC, Quận 1, TP.HCM|Lớp CNTT21A",
            "2100003742|Trần Thị Học|hoc2@student.nttu.edu.vn|0902222222|456 Đường XYZ, Quận 2, TP.HCM|Lớp CNTT21A",
            "2100003743|Lê Văn Thực|thuc3@student.nttu.edu.vn|0903333333|789 Đường DEF, Quận 3, TP.HCM|Lớp CNTT21B",
            "2100003744|Phạm Thị Tập|tap4@student.nttu.edu.vn|0904444444|321 Đường GHI, Quận 4, TP.HCM|Lớp CNTT21B",
            "2100003745|Hoàng Văn Hành|hanh5@student.nttu.edu.vn|0905555555|654 Đường JKL, Quận 5, TP.HCM|Lớp CNTT21C",
            "2100003746|Võ Thị Nghề|nghe6@student.nttu.edu.vn|0906666666|987 Đường MNO, Quận 6, TP.HCM|Lớp CNTT21C",
            "2100003747|Đặng Văn Việc|viec7@student.nttu.edu.vn|0907777777|147 Đường PQR, Quận 7, TP.HCM|Lớp CNTT21D",
            "2100003748|Bùi Thị Làm|lam8@student.nttu.edu.vn|0908888888|258 Đường STU, Quận 8, TP.HCM|Lớp CNTT21D"
        };

        for (int i = 0; i < studentData.length; i++) {
            String[] parts = studentData[i].split("\\|");
            String code = parts[0];
            String name = parts[1];
            String email = parts[2];
            String phone = parts[3];
            String address = parts[4];
            String className = parts[5];

            if (userRepository.existsByEmail(email)) {
                log.info("Student with email {} already exists, skipping...", email);
                Optional<User> existingUser = userRepository.findByEmail(email);
                if (existingUser.isPresent()) {
                    Optional<Student> existingStudent = studentRepository.findByUser(existingUser.get());
                    if (existingStudent.isPresent()) {
                        students.add(existingStudent.get());
                    }
                }
                continue;
            }

            User user = new User();
            user.setEmail(email);
            user.setName(name);
            user.setRole(User.Role.STUDENT);
            user.setGoogleId("student-" + code + "-" + System.currentTimeMillis());
            user = userRepository.save(user);

            Student student = new Student();
            student.setUser(user);
            student.setStudentCode(code);
            student.setPhone(phone);
            student.setAddress(address);
            student.setClassName(className);
            // Phân bổ giảng viên hướng dẫn (luân phiên)
            if (!lecturers.isEmpty()) {
                student.setLecturer(lecturers.get(i % lecturers.size()));
            }
            student = studentRepository.save(student);

            students.add(student);
            log.info("Created student: {} ({})", name, code);
        }

        return students;
    }

    private List<Company> createCompanies(List<Lecturer> lecturers) {
        log.info("Creating companies...");
        List<Company> companies = new ArrayList<>();

        String[] companyData = {
            "Công ty TNHH Công nghệ ABC|Công nghệ thông tin|123 Đường Nguyễn Huệ, Quận 1, TP.HCM|0281234567|contact@abc-tech.vn|https://abc-tech.vn|Nguyễn Văn Giám Đốc|Công ty chuyên về phát triển phần mềm và ứng dụng di động",
            "Tập đoàn XYZ Solutions|Công nghệ thông tin|456 Đường Lê Lợi, Quận 3, TP.HCM|0282345678|info@xyz-solutions.com|https://xyz-solutions.com|Trần Thị Quản Lý|Tập đoàn công nghệ hàng đầu về giải pháp doanh nghiệp",
            "Công ty CP Phần mềm DEF|Công nghệ thông tin|789 Đường Pasteur, Quận 3, TP.HCM|0283456789|hr@def-software.vn|https://def-software.vn|Lê Văn Nhân Sự|Chuyên phát triển phần mềm quản lý và hệ thống ERP",
            "Doanh nghiệp GHI Digital|Marketing & Công nghệ|321 Đường Võ Văn Tần, Quận 3, TP.HCM|0284567890|hello@ghi-digital.com|https://ghi-digital.com|Phạm Thị Marketing|Agency chuyên về digital marketing và phát triển web"
        };

        for (int i = 0; i < companyData.length; i++) {
            String[] parts = companyData[i].split("\\|");
            String name = parts[0];
            String industry = parts[1];
            String address = parts[2];
            String phone = parts[3];
            String email = parts[4];
            String website = parts[5];
            String contactPerson = parts[6];
            String description = parts[7];

            if (userRepository.existsByEmail(email)) {
                log.info("Company with email {} already exists, skipping...", email);
                Optional<User> existingUser = userRepository.findByEmail(email);
                if (existingUser.isPresent()) {
                    Optional<Company> existingCompany = companyRepository.findByUser(existingUser.get());
                    if (existingCompany.isPresent()) {
                        companies.add(existingCompany.get());
                    }
                }
                continue;
            }

            User user = new User();
            user.setEmail(email);
            user.setName(contactPerson);
            user.setRole(User.Role.COMPANY);
            user.setGoogleId("company-" + (i + 1) + "-" + System.currentTimeMillis());
            user = userRepository.save(user);

            Company company = new Company();
            company.setUser(user);
            company.setName(name);
            company.setIndustry(industry);
            company.setAddress(address);
            company.setPhone(phone);
            company.setEmail(email);
            company.setWebsite(website);
            company.setContactPerson(contactPerson);
            company.setDescription(description);
            company.setApprovalStatus(Company.ApprovalStatus.APPROVED);
            // Phân bổ giảng viên phụ trách (luân phiên)
            if (!lecturers.isEmpty()) {
                company.setLecturer(lecturers.get(i % lecturers.size()));
            }
            company = companyRepository.save(company);

            companies.add(company);
            log.info("Created company: {}", name);
        }

        return companies;
    }

    private List<InternshipPeriod> createInternshipPeriods() {
        log.info("Creating internship periods...");
        List<InternshipPeriod> periods = new ArrayList<>();

        // Kỳ thực tập hiện tại (đang active)
        InternshipPeriod currentPeriod = new InternshipPeriod();
        currentPeriod.setName("Kỳ thực tập Hè 2024");
        currentPeriod.setStartDate(LocalDate.of(2024, 6, 1));
        currentPeriod.setEndDate(LocalDate.of(2024, 8, 31));
        currentPeriod.setRegistrationStart(LocalDate.of(2024, 4, 1));
        currentPeriod.setRegistrationEnd(LocalDate.of(2024, 5, 15));
        currentPeriod.setReportDeadline(LocalDate.of(2024, 9, 15));
        currentPeriod.setDescription("Kỳ thực tập hè năm 2024 cho sinh viên năm 3 và năm 4");
        currentPeriod.setActive(true);
        currentPeriod = internshipPeriodRepository.save(currentPeriod);
        periods.add(currentPeriod);
        log.info("Created internship period: {}", currentPeriod.getName());

        // Kỳ thực tập đã qua
        InternshipPeriod pastPeriod = new InternshipPeriod();
        pastPeriod.setName("Kỳ thực tập Hè 2023");
        pastPeriod.setStartDate(LocalDate.of(2023, 6, 1));
        pastPeriod.setEndDate(LocalDate.of(2023, 8, 31));
        pastPeriod.setRegistrationStart(LocalDate.of(2023, 4, 1));
        pastPeriod.setRegistrationEnd(LocalDate.of(2023, 5, 15));
        pastPeriod.setReportDeadline(LocalDate.of(2023, 9, 15));
        pastPeriod.setDescription("Kỳ thực tập hè năm 2023");
        pastPeriod.setActive(false);
        pastPeriod = internshipPeriodRepository.save(pastPeriod);
        periods.add(pastPeriod);
        log.info("Created internship period: {}", pastPeriod.getName());

        return periods;
    }

    private List<InternshipRegistration> createInternshipRegistrations(
            List<Student> students, List<Company> companies, List<InternshipPeriod> periods) {
        log.info("Creating internship registrations...");
        List<InternshipRegistration> registrations = new ArrayList<>();
        InternshipPeriod activePeriod = periods.stream()
                .filter(InternshipPeriod::getActive)
                .findFirst()
                .orElse(periods.get(0));

        // Tạo đăng ký cho một số sinh viên
        for (int i = 0; i < Math.min(students.size(), companies.size() * 2); i++) {
            Student student = students.get(i);
            Company company = companies.get(i % companies.size());

            if (internshipRegistrationRepository.existsByStudentAndPeriod(student, activePeriod)) {
                log.info("Registration already exists for student {} in period {}, skipping...",
                        student.getStudentCode(), activePeriod.getName());
                continue;
            }

            InternshipRegistration registration = new InternshipRegistration();
            registration.setStudent(student);
            registration.setCompany(company);
            registration.setPeriod(activePeriod);
            
            // Một số đăng ký đã được duyệt, một số đang chờ
            if (i < 4) {
                registration.setStatus(InternshipRegistration.RegistrationStatus.APPROVED);
                registration.setCompanyApproved(true);
                registration.setAdminApproved(true);
            } else if (i < 6) {
                registration.setStatus(InternshipRegistration.RegistrationStatus.PENDING);
                registration.setCompanyApproved(true);
                registration.setAdminApproved(false);
            } else {
                registration.setStatus(InternshipRegistration.RegistrationStatus.PENDING);
                registration.setCompanyApproved(false);
                registration.setAdminApproved(false);
            }
            
            registration.setNotes("Đăng ký thực tập tại " + company.getName());
            registration = internshipRegistrationRepository.save(registration);
            registrations.add(registration);
            log.info("Created registration for student {} at company {}", 
                    student.getStudentCode(), company.getName());
        }

        return registrations;
    }

    private List<ReportPeriod> createReportPeriods(
            List<InternshipPeriod> periods, List<Lecturer> lecturers, List<Company> companies) {
        log.info("Creating report periods...");
        List<ReportPeriod> reportPeriods = new ArrayList<>();
        InternshipPeriod activePeriod = periods.stream()
                .filter(InternshipPeriod::getActive)
                .findFirst()
                .orElse(periods.get(0));

        // Tạo các đợt báo cáo tuần
        for (int week = 1; week <= 4; week++) {
            ReportPeriod reportPeriod = new ReportPeriod();
            reportPeriod.setPeriod(activePeriod);
            reportPeriod.setName("Báo cáo tuần " + week);
            reportPeriod.setSequenceNumber(week);
            reportPeriod.setReportType(Report.ReportType.WEEKLY);
            reportPeriod.setSubmissionStart(activePeriod.getStartDate().plusWeeks(week - 1));
            reportPeriod.setSubmissionEnd(activePeriod.getStartDate().plusWeeks(week));
            reportPeriod.setDescription("Báo cáo tiến độ tuần thứ " + week);
            reportPeriod.setLecturer(lecturers.get(0));
            reportPeriod.setActive(true);
            reportPeriod = reportPeriodRepository.save(reportPeriod);
            reportPeriods.add(reportPeriod);
            log.info("Created report period: {}", reportPeriod.getName());
        }

        // Tạo đợt báo cáo cuối kỳ
        ReportPeriod finalReport = new ReportPeriod();
        finalReport.setPeriod(activePeriod);
        finalReport.setName("Báo cáo cuối kỳ");
        finalReport.setSequenceNumber(5);
        finalReport.setReportType(Report.ReportType.FINAL);
        finalReport.setSubmissionStart(activePeriod.getEndDate().minusWeeks(2));
        finalReport.setSubmissionEnd(activePeriod.getReportDeadline());
        finalReport.setDescription("Báo cáo tổng kết cuối kỳ thực tập");
        finalReport.setLecturer(lecturers.get(0));
        finalReport.setActive(true);
        finalReport = reportPeriodRepository.save(finalReport);
        reportPeriods.add(finalReport);
        log.info("Created report period: {}", finalReport.getName());

        return reportPeriods;
    }

    private void createReports(
            List<Student> students, List<InternshipRegistration> registrations, 
            List<ReportPeriod> reportPeriods) {
        log.info("Creating reports...");
        
        List<ReportPeriod> weeklyReports = reportPeriods.stream()
                .filter(rp -> rp.getReportType() == Report.ReportType.WEEKLY)
                .toList();
        ReportPeriod finalReport = reportPeriods.stream()
                .filter(rp -> rp.getReportType() == Report.ReportType.FINAL)
                .findFirst()
                .orElse(null);

        int reportCount = 0;
        for (InternshipRegistration registration : registrations) {
            if (registration.getStatus() != InternshipRegistration.RegistrationStatus.APPROVED) {
                continue;
            }

            // Tạo báo cáo tuần cho 2 tuần đầu
            for (int i = 0; i < Math.min(2, weeklyReports.size()); i++) {
                ReportPeriod reportPeriod = weeklyReports.get(i);
                
                Report report = new Report();
                report.setStudent(registration.getStudent());
                report.setRegistration(registration);
                report.setReportPeriod(reportPeriod);
                report.setReportType(Report.ReportType.WEEKLY);
                report.setTitle("Báo cáo tuần " + reportPeriod.getSequenceNumber());
                report.setDescription("Báo cáo tiến độ công việc tuần thứ " + reportPeriod.getSequenceNumber() + 
                        " tại " + registration.getCompany().getName());
                report.setFilePath("/uploads/reports/week" + reportPeriod.getSequenceNumber() + 
                        "_" + registration.getStudent().getStudentCode() + ".pdf");
                report.setFileName("BaoCaoTuan" + reportPeriod.getSequenceNumber() + ".pdf");
                
                if (i == 0) {
                    report.setStatus(Report.ReportStatus.APPROVED);
                    report.setScore(8.5);
                } else {
                    report.setStatus(Report.ReportStatus.REVIEWED);
                    report.setScore(8.0);
                }
                
                report = reportRepository.save(report);
                reportCount++;
                log.info("Created report: {} for student {}", report.getTitle(), 
                        registration.getStudent().getStudentCode());
            }

            // Tạo báo cáo cuối kỳ cho một số sinh viên
            if (finalReport != null && reportCount % 3 == 0) {
                Report report = new Report();
                report.setStudent(registration.getStudent());
                report.setRegistration(registration);
                report.setReportPeriod(finalReport);
                report.setReportType(Report.ReportType.FINAL);
                report.setTitle("Báo cáo cuối kỳ thực tập");
                report.setDescription("Báo cáo tổng kết quá trình thực tập tại " + 
                        registration.getCompany().getName());
                report.setFilePath("/uploads/reports/final_" + 
                        registration.getStudent().getStudentCode() + ".pdf");
                report.setFileName("BaoCaoCuoiKy.pdf");
                report.setStatus(Report.ReportStatus.SUBMITTED);
                report = reportRepository.save(report);
                reportCount++;
                log.info("Created final report for student {}", registration.getStudent().getStudentCode());
            }
        }
    }

    private void createEvaluations(
            List<Student> students, List<InternshipRegistration> registrations,
            List<Lecturer> lecturers, List<Company> companies) {
        log.info("Creating evaluations...");
        
        for (InternshipRegistration registration : registrations) {
            if (registration.getStatus() != InternshipRegistration.RegistrationStatus.APPROVED) {
                continue;
            }

            // Đánh giá từ công ty
            Evaluation companyEvaluation = new Evaluation();
            companyEvaluation.setStudent(registration.getStudent());
            companyEvaluation.setRegistration(registration);
            companyEvaluation.setEvaluatorType(Evaluation.EvaluatorType.COMPANY);
            companyEvaluation.setCompany(registration.getCompany());
            companyEvaluation.setScore(8.5);
            companyEvaluation.setSkillScore(8.0);
            companyEvaluation.setAttitudeScore(9.0);
            companyEvaluation.setWorkResultScore(8.5);
            companyEvaluation.setComment("Sinh viên có thái độ làm việc tích cực, chủ động học hỏi. " +
                    "Kỹ năng chuyên môn tốt, hoàn thành tốt các nhiệm vụ được giao.");
            companyEvaluation = evaluationRepository.save(companyEvaluation);
            log.info("Created company evaluation for student {}", 
                    registration.getStudent().getStudentCode());

            // Đánh giá từ giảng viên (nếu có)
            if (registration.getStudent().getLecturer() != null) {
                Evaluation lecturerEvaluation = new Evaluation();
                lecturerEvaluation.setStudent(registration.getStudent());
                lecturerEvaluation.setRegistration(registration);
                lecturerEvaluation.setEvaluatorType(Evaluation.EvaluatorType.LECTURER);
                lecturerEvaluation.setLecturer(registration.getStudent().getLecturer());
                lecturerEvaluation.setScore(8.0);
                lecturerEvaluation.setSkillScore(8.0);
                lecturerEvaluation.setAttitudeScore(8.5);
                lecturerEvaluation.setWorkResultScore(7.5);
                lecturerEvaluation.setComment("Sinh viên tham gia thực tập đúng quy định, " +
                        "báo cáo đầy đủ và đúng hạn. Cần cải thiện thêm kỹ năng thực hành.");
                lecturerEvaluation = evaluationRepository.save(lecturerEvaluation);
                log.info("Created lecturer evaluation for student {}", 
                        registration.getStudent().getStudentCode());
            }
        }
    }

    private void createInternshipProgress(
            List<Student> students, List<InternshipRegistration> registrations) {
        log.info("Creating internship progress...");
        
        for (InternshipRegistration registration : registrations) {
            if (registration.getStatus() != InternshipRegistration.RegistrationStatus.APPROVED) {
                continue;
            }

            // Tạo tiến độ cho 3 tuần đầu
            for (int week = 1; week <= 3; week++) {
                InternshipProgress progress = new InternshipProgress();
                progress.setStudent(registration.getStudent());
                progress.setRegistration(registration);
                progress.setWeek(week);
                progress.setProgressDate(registration.getPeriod().getStartDate().plusWeeks(week - 1));
                progress.setContent("Tuần " + week + ": " +
                        "- Làm quen với môi trường làm việc\n" +
                        "- Học các công nghệ và công cụ sử dụng trong dự án\n" +
                        "- Tham gia các cuộc họp nhóm\n" +
                        "- Bắt đầu thực hiện các task được giao");
                progress.setFilePath("/uploads/progress/week" + week + "_" + 
                        registration.getStudent().getStudentCode() + ".pdf");
                
                if (week == 1) {
                    progress.setStatus(InternshipProgress.ProgressStatus.APPROVED);
                    progress.setLecturerApproved(true);
                    progress.setCompanyApproved(true);
                    progress.setScore(8.0);
                } else if (week == 2) {
                    progress.setStatus(InternshipProgress.ProgressStatus.APPROVED);
                    progress.setLecturerApproved(true);
                    progress.setCompanyApproved(true);
                    progress.setScore(8.5);
                } else {
                    progress.setStatus(InternshipProgress.ProgressStatus.PENDING);
                    progress.setLecturerApproved(false);
                    progress.setCompanyApproved(false);
                }
                
                progress = internshipProgressRepository.save(progress);
                log.info("Created progress for student {} week {}", 
                        registration.getStudent().getStudentCode(), week);
            }
        }
    }
}

