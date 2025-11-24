package org.internshipmanagement.repository;

import org.internshipmanagement.model.ReportPeriod;
import org.internshipmanagement.model.InternshipPeriod;
import org.internshipmanagement.model.Lecturer;
import org.internshipmanagement.model.Company;
import org.internshipmanagement.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportPeriodRepository extends JpaRepository<ReportPeriod, Long> {
    List<ReportPeriod> findByPeriod(InternshipPeriod period);
    List<ReportPeriod> findByPeriodAndActive(InternshipPeriod period, Boolean active);
    List<ReportPeriod> findByLecturer(Lecturer lecturer);
    List<ReportPeriod> findByCompany(Company company);
    List<ReportPeriod> findByCompanyAndActive(Company company, Boolean active);
    
    @Query("SELECT DISTINCT rp FROM ReportPeriod rp " +
           "LEFT JOIN FETCH rp.period p " +
           "LEFT JOIN FETCH p.lecturer l " +
           "LEFT JOIN FETCH rp.company c " +
           "WHERE rp.company = :company " +
           "ORDER BY p.startDate DESC, rp.sequenceNumber ASC")
    List<ReportPeriod> findByCompanyWithJoins(@Param("company") Company company);
    Optional<ReportPeriod> findByPeriodAndSequenceNumber(InternshipPeriod period, Integer sequenceNumber);
    Optional<ReportPeriod> findByPeriodAndCompanyAndSequenceNumber(InternshipPeriod period, Company company, Integer sequenceNumber);
    List<ReportPeriod> findByPeriodAndReportType(InternshipPeriod period, Report.ReportType reportType);
    
    @Query("SELECT rp FROM ReportPeriod rp LEFT JOIN FETCH rp.period p LEFT JOIN FETCH p.lecturer WHERE rp.period = :period")
    List<ReportPeriod> findByPeriodWithJoins(@Param("period") InternshipPeriod period);
    
    @Query("SELECT rp FROM ReportPeriod rp LEFT JOIN FETCH rp.period p LEFT JOIN FETCH p.lecturer WHERE rp.id = :id")
    Optional<ReportPeriod> findByIdWithJoins(@Param("id") Long id);
    
    @Query("SELECT rp FROM ReportPeriod rp LEFT JOIN FETCH rp.period p LEFT JOIN FETCH p.lecturer WHERE rp.period IN :periods")
    List<ReportPeriod> findByPeriodsWithJoins(@Param("periods") List<InternshipPeriod> periods);
}

