package org.internshipmanagement.repository;

import org.internshipmanagement.model.InternshipRegistration;
import org.internshipmanagement.model.Student;
import org.internshipmanagement.model.Company;
import org.internshipmanagement.model.InternshipPeriod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InternshipRegistrationRepository extends JpaRepository<InternshipRegistration, Long> {
    List<InternshipRegistration> findByStudent(Student student);
    
    @Query("SELECT DISTINCT r FROM InternshipRegistration r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH s.user " +
           "LEFT JOIN FETCH r.company c " +
           "LEFT JOIN FETCH c.user " +
           "LEFT JOIN FETCH r.period p " +
           "LEFT JOIN FETCH p.lecturer " +
           "WHERE r.student = :student")
    List<InternshipRegistration> findByStudentWithJoins(@Param("student") Student student);
    
    List<InternshipRegistration> findByCompany(Company company);
    
    @Query("SELECT DISTINCT r FROM InternshipRegistration r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH s.user " +
           "LEFT JOIN FETCH r.company c " +
           "LEFT JOIN FETCH c.user " +
           "LEFT JOIN FETCH r.period p " +
           "LEFT JOIN FETCH p.lecturer " +
           "WHERE r.company = :company")
    List<InternshipRegistration> findByCompanyWithJoins(@Param("company") Company company);
    
    List<InternshipRegistration> findByPeriod(InternshipPeriod period);
    Optional<InternshipRegistration> findByStudentAndPeriod(Student student, InternshipPeriod period);
    boolean existsByStudentAndPeriod(Student student, InternshipPeriod period);
    long countByPeriodAndStatusAndAdminApproved(InternshipPeriod period, InternshipRegistration.RegistrationStatus status, Boolean adminApproved);
    List<InternshipRegistration> findByPeriodAndStatusAndAdminApproved(InternshipPeriod period, InternshipRegistration.RegistrationStatus status, Boolean adminApproved);
    
    @Query("SELECT DISTINCT r FROM InternshipRegistration r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH s.user " +
           "LEFT JOIN FETCH s.lecturer " +
           "LEFT JOIN FETCH r.company c " +
           "LEFT JOIN FETCH c.user " +
           "LEFT JOIN FETCH r.period p " +
           "LEFT JOIN FETCH p.lecturer " +
           "WHERE r.period = :period AND r.status = :status AND r.adminApproved = :adminApproved")
    List<InternshipRegistration> findByPeriodAndStatusAndAdminApprovedWithJoins(
        @Param("period") InternshipPeriod period,
        @Param("status") InternshipRegistration.RegistrationStatus status,
        @Param("adminApproved") Boolean adminApproved);
    
    @Query("SELECT r FROM InternshipRegistration r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH s.user " +
           "LEFT JOIN FETCH s.lecturer " +
           "LEFT JOIN FETCH r.company c " +
           "LEFT JOIN FETCH c.user " +
           "LEFT JOIN FETCH r.period p " +
           "LEFT JOIN FETCH p.lecturer " +
           "WHERE r.period = :period AND r.status = :status")
    List<InternshipRegistration> findByPeriodAndStatusWithJoins(
        @Param("period") InternshipPeriod period,
        @Param("status") InternshipRegistration.RegistrationStatus status);
    
    @Query("SELECT r FROM InternshipRegistration r WHERE r.period = :period " +
           "AND r.status = :status AND r.adminApproved = :adminApproved " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(r.student.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.student.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.company.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<InternshipRegistration> findByPeriodAndStatusAndAdminApprovedWithFilter(
        @Param("period") InternshipPeriod period,
        @Param("status") InternshipRegistration.RegistrationStatus status,
        @Param("adminApproved") Boolean adminApproved,
        @Param("keyword") String keyword,
        Pageable pageable);
    
    @Query("SELECT r FROM InternshipRegistration r " +
           "WHERE r.company = :company " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(r.student.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.student.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.period.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR r.status = :status) " +
           "ORDER BY r.createdAt DESC")
    Page<InternshipRegistration> findByCompanyWithFilter(
        @Param("company") Company company,
        @Param("keyword") String keyword,
        @Param("status") InternshipRegistration.RegistrationStatus status,
        Pageable pageable);
    
    @Query("SELECT r FROM InternshipRegistration r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH s.user " +
           "LEFT JOIN FETCH r.company " +
           "LEFT JOIN FETCH r.period " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.company.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.period.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:periodId IS NULL OR r.period.id = :periodId) " +
           "AND (:companyId IS NULL OR r.company.id = :companyId) " +
           "AND (:status IS NULL OR r.status = :status)")
    Page<InternshipRegistration> findAllWithFilter(
        @Param("keyword") String keyword,
        @Param("periodId") Long periodId,
        @Param("companyId") Long companyId,
        @Param("status") InternshipRegistration.RegistrationStatus status,
        Pageable pageable);
    
    // Dashboard statistics
    long countByStatus(InternshipRegistration.RegistrationStatus status);
    List<InternshipRegistration> findTop10ByOrderByCreatedAtDesc();
    List<InternshipRegistration> findByCreatedAtAfter(LocalDateTime dateTime);
    
    // Period details methods
    Page<InternshipRegistration> findByPeriod(InternshipPeriod period, Pageable pageable);
    long countByPeriod(InternshipPeriod period);
    long countByPeriodAndStatus(InternshipPeriod period, InternshipRegistration.RegistrationStatus status);
    
    @Query(value = "SELECT DISTINCT r FROM InternshipRegistration r " +
           "LEFT JOIN FETCH r.student s " +
           "LEFT JOIN FETCH s.user " +
           "LEFT JOIN FETCH r.company c " +
           "WHERE r.period = :period")
    List<InternshipRegistration> findByPeriodWithJoins(@Param("period") InternshipPeriod period);
}

