package org.internshipmanagement.repository;

import org.internshipmanagement.model.Report;
import org.internshipmanagement.model.Report.ReportType;
import org.internshipmanagement.model.Student;
import org.internshipmanagement.model.InternshipRegistration;
import org.internshipmanagement.model.ReportPeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByStudent(Student student);
    List<Report> findByRegistration(InternshipRegistration registration);
    List<Report> findByStudentAndReportType(Student student, ReportType reportType);
    List<Report> findByReportPeriod(ReportPeriod reportPeriod);
    
    @Query("SELECT r FROM Report r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH s.user u " +
           "LEFT JOIN FETCH r.registration reg " +
           "WHERE r.reportPeriod = :reportPeriod " +
           "ORDER BY r.createdAt DESC")
    List<Report> findByReportPeriodWithJoins(@Param("reportPeriod") ReportPeriod reportPeriod);
    
    // Dashboard statistics
    long countByScoredFalse();
    List<Report> findTop10ByOrderBySubmittedAtDesc();
}
