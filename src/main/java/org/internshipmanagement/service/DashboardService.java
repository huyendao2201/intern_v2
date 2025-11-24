package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final CompanyRepository companyRepository;
    private final StudentClassRepository classRepository;
    private final InternshipPeriodRepository periodRepository;
    private final InternshipRegistrationRepository registrationRepository;
    private final ReportRepository reportRepository;
    private final EvaluationRepository evaluationRepository;

    /**
     * Get dashboard statistics for admin
     */
    @Transactional(readOnly = true)
    public DashboardStats getAdminDashboardStats() {
        DashboardStats stats = new DashboardStats();
        
        try {
            // Basic counts
            stats.setTotalStudents(studentRepository.count());
            stats.setTotalLecturers(lecturerRepository.count());
            stats.setTotalCompanies(companyRepository.count());
            stats.setTotalClasses(classRepository.count());
            stats.setTotalPeriods(periodRepository.count());
            
            // Company approval stats
            stats.setApprovedCompanies(companyRepository.countByApprovalStatus(Company.ApprovalStatus.APPROVED));
            stats.setPendingCompanies(companyRepository.countByApprovalStatus(Company.ApprovalStatus.PENDING));
            
            // Active periods
            stats.setActivePeriods(periodRepository.countByActiveTrue());
            
            // Registration stats
            stats.setTotalRegistrations(registrationRepository.count());
            stats.setPendingRegistrations(registrationRepository.countByStatus(InternshipRegistration.RegistrationStatus.PENDING));
            stats.setApprovedRegistrations(registrationRepository.countByStatus(InternshipRegistration.RegistrationStatus.APPROVED));
            stats.setRejectedRegistrations(registrationRepository.countByStatus(InternshipRegistration.RegistrationStatus.REJECTED));
            
            // Report stats
            stats.setTotalReports(reportRepository.count());
            stats.setUnscoredReports(reportRepository.countByScoredFalse());
        } catch (Exception e) {
            // Return stats with default values if error
            log.error("Error getting dashboard stats", e);
        }
        
        return stats;
    }

    /**
     * Get students distribution by class
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getStudentsByClass() {
        Map<String, Long> distribution = new LinkedHashMap<>();
        
        try {
            List<StudentClass> classes = classRepository.findAll();
            
            for (StudentClass studentClass : classes) {
                long count = studentRepository.countByStudentClass(studentClass);
                distribution.put(studentClass.getClassCode(), count);
            }
        } catch (Exception e) {
            log.error("Error getting students by class", e);
        }
        
        return distribution;
    }

    /**
     * Get registration status distribution
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getRegistrationStatusDistribution() {
        Map<String, Long> distribution = new LinkedHashMap<>();
        
        try {
            distribution.put("Chờ duyệt", registrationRepository.countByStatus(InternshipRegistration.RegistrationStatus.PENDING));
            distribution.put("Đã duyệt", registrationRepository.countByStatus(InternshipRegistration.RegistrationStatus.APPROVED));
            distribution.put("Từ chối", registrationRepository.countByStatus(InternshipRegistration.RegistrationStatus.REJECTED));
        } catch (Exception e) {
            log.error("Error getting registration status distribution", e);
            distribution.put("Chờ duyệt", 0L);
            distribution.put("Đã duyệt", 0L);
            distribution.put("Từ chối", 0L);
        }
        
        return distribution;
    }

    /**
     * Get recent activities
     */
    @Transactional(readOnly = true)
    public List<RecentActivity> getRecentActivities(int limit) {
        List<RecentActivity> activities = new ArrayList<>();
        
        try {
            // Recent registrations
            List<InternshipRegistration> recentRegistrations = registrationRepository
                .findTop10ByOrderByCreatedAtDesc();
            
            for (InternshipRegistration reg : recentRegistrations) {
                if (activities.size() >= limit) break;
                
                try {
                    RecentActivity activity = new RecentActivity();
                    activity.setType("REGISTRATION");
                    activity.setTitle("Đăng ký thực tập mới");
                    activity.setDescription(reg.getStudent().getUser().getName() + " đăng ký thực tập tại " + 
                        (reg.getCompany() != null ? reg.getCompany().getName() : "N/A"));
                    activity.setTimestamp(reg.getCreatedAt());
                    activity.setStatus(reg.getStatus().name());
                    activities.add(activity);
                } catch (Exception e) {
                    // Skip this activity if error
                    continue;
                }
            }
            
            // Recent reports
            List<Report> recentReports = reportRepository.findTop10ByOrderBySubmittedAtDesc();
            
            for (Report report : recentReports) {
                if (activities.size() >= limit) break;
                
                try {
                    RecentActivity activity = new RecentActivity();
                    activity.setType("REPORT");
                    activity.setTitle("Báo cáo mới");
                    activity.setDescription(report.getStudent().getUser().getName() + " nộp báo cáo: " + report.getTitle());
                    activity.setTimestamp(report.getSubmittedAt());
                    activity.setStatus(report.getScored() ? "SCORED" : "PENDING");
                    activities.add(activity);
                } catch (Exception e) {
                    // Skip this activity if error
                    continue;
                }
            }
            
            // Sort by timestamp descending
            activities.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
        } catch (Exception e) {
            // Return empty list if error
        }
        
        return activities.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * Get companies by approval status
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getCompaniesByStatus() {
        Map<String, Long> distribution = new LinkedHashMap<>();
        
        try {
            distribution.put("Đã duyệt", companyRepository.countByApprovalStatus(Company.ApprovalStatus.APPROVED));
            distribution.put("Chờ duyệt", companyRepository.countByApprovalStatus(Company.ApprovalStatus.PENDING));
            distribution.put("Từ chối", companyRepository.countByApprovalStatus(Company.ApprovalStatus.REJECTED));
        } catch (Exception e) {
            // Return default values if error
            distribution.put("Đã duyệt", 0L);
            distribution.put("Chờ duyệt", 0L);
            distribution.put("Từ chối", 0L);
        }
        
        return distribution;
    }

    /**
     * Get monthly registration trend (last 6 months)
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getMonthlyRegistrationTrend() {
        Map<String, Long> trend = new LinkedHashMap<>();
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);
        
        List<InternshipRegistration> registrations = registrationRepository
            .findByCreatedAtAfter(sixMonthsAgo);
        
        // Group by month
        Map<String, Long> grouped = registrations.stream()
            .collect(Collectors.groupingBy(
                reg -> reg.getCreatedAt().getMonth().toString() + " " + reg.getCreatedAt().getYear(),
                Collectors.counting()
            ));
        
        return grouped;
    }

    /**
     * Dashboard statistics DTO
     */
    public static class DashboardStats {
        private long totalStudents;
        private long totalLecturers;
        private long totalCompanies;
        private long totalClasses;
        private long totalPeriods;
        private long approvedCompanies;
        private long pendingCompanies;
        private long activePeriods;
        private long totalRegistrations;
        private long pendingRegistrations;
        private long approvedRegistrations;
        private long rejectedRegistrations;
        private long totalReports;
        private long unscoredReports;

        // Getters and setters
        public long getTotalStudents() { return totalStudents; }
        public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
        
        public long getTotalLecturers() { return totalLecturers; }
        public void setTotalLecturers(long totalLecturers) { this.totalLecturers = totalLecturers; }
        
        public long getTotalCompanies() { return totalCompanies; }
        public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }
        
        public long getTotalClasses() { return totalClasses; }
        public void setTotalClasses(long totalClasses) { this.totalClasses = totalClasses; }
        
        public long getTotalPeriods() { return totalPeriods; }
        public void setTotalPeriods(long totalPeriods) { this.totalPeriods = totalPeriods; }
        
        public long getApprovedCompanies() { return approvedCompanies; }
        public void setApprovedCompanies(long approvedCompanies) { this.approvedCompanies = approvedCompanies; }
        
        public long getPendingCompanies() { return pendingCompanies; }
        public void setPendingCompanies(long pendingCompanies) { this.pendingCompanies = pendingCompanies; }
        
        public long getActivePeriods() { return activePeriods; }
        public void setActivePeriods(long activePeriods) { this.activePeriods = activePeriods; }
        
        public long getTotalRegistrations() { return totalRegistrations; }
        public void setTotalRegistrations(long totalRegistrations) { this.totalRegistrations = totalRegistrations; }
        
        public long getPendingRegistrations() { return pendingRegistrations; }
        public void setPendingRegistrations(long pendingRegistrations) { this.pendingRegistrations = pendingRegistrations; }
        
        public long getApprovedRegistrations() { return approvedRegistrations; }
        public void setApprovedRegistrations(long approvedRegistrations) { this.approvedRegistrations = approvedRegistrations; }
        
        public long getRejectedRegistrations() { return rejectedRegistrations; }
        public void setRejectedRegistrations(long rejectedRegistrations) { this.rejectedRegistrations = rejectedRegistrations; }
        
        public long getTotalReports() { return totalReports; }
        public void setTotalReports(long totalReports) { this.totalReports = totalReports; }
        
        public long getUnscoredReports() { return unscoredReports; }
        public void setUnscoredReports(long unscoredReports) { this.unscoredReports = unscoredReports; }
    }

    /**
     * Recent activity DTO
     */
    public static class RecentActivity {
        private String type;
        private String title;
        private String description;
        private LocalDateTime timestamp;
        private String status;

        // Getters and setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
