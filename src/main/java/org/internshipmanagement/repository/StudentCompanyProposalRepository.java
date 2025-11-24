package org.internshipmanagement.repository;

import org.internshipmanagement.model.InternshipPeriod;
import org.internshipmanagement.model.Student;
import org.internshipmanagement.model.StudentCompanyProposal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentCompanyProposalRepository extends JpaRepository<StudentCompanyProposal, Long> {
    
    // Find by student
    List<StudentCompanyProposal> findByStudent(Student student);
    
    Page<StudentCompanyProposal> findByStudent(Student student, Pageable pageable);
    
    // Find by student and period
    List<StudentCompanyProposal> findByStudentAndPeriod(Student student, InternshipPeriod period);
    
    // Find by status
    List<StudentCompanyProposal> findByStatus(StudentCompanyProposal.ApprovalStatus status);
    
    Page<StudentCompanyProposal> findByStatus(StudentCompanyProposal.ApprovalStatus status, Pageable pageable);
    
    // Find by period
    List<StudentCompanyProposal> findByPeriod(InternshipPeriod period);
    
    Page<StudentCompanyProposal> findByPeriod(InternshipPeriod period, Pageable pageable);
    
    // Find by period with JOIN FETCH to avoid LazyInitializationException
    @Query("SELECT p FROM StudentCompanyProposal p " +
           "LEFT JOIN FETCH p.student s " +
           "LEFT JOIN FETCH s.user " +
           "LEFT JOIN FETCH p.period " +
           "LEFT JOIN FETCH p.approvedBy " +
           "LEFT JOIN FETCH p.createdCompany " +
           "WHERE p.period = :period " +
           "ORDER BY p.submittedAt DESC")
    List<StudentCompanyProposal> findByPeriodWithJoins(@Param("period") InternshipPeriod period);
    
    // Find by period and status
    Page<StudentCompanyProposal> findByPeriodAndStatus(
        InternshipPeriod period, 
        StudentCompanyProposal.ApprovalStatus status, 
        Pageable pageable
    );
    
    // Count by status
    long countByStatus(StudentCompanyProposal.ApprovalStatus status);
    
    long countByPeriodAndStatus(InternshipPeriod period, StudentCompanyProposal.ApprovalStatus status);
    
    // Search with filters
    @Query("SELECT p FROM StudentCompanyProposal p " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(p.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.student.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.internshipPosition) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR p.status = :status) " +
           "AND (:periodId IS NULL OR p.period.id = :periodId)")
    Page<StudentCompanyProposal> searchProposals(
        @Param("keyword") String keyword,
        @Param("status") StudentCompanyProposal.ApprovalStatus status,
        @Param("periodId") Long periodId,
        Pageable pageable
    );
    
    // Check if student already has proposal for period
    @Query("SELECT COUNT(p) > 0 FROM StudentCompanyProposal p " +
           "WHERE p.student = :student AND p.period = :period " +
           "AND p.status IN ('PENDING', 'UNDER_REVIEW', 'APPROVED')")
    boolean existsActiveProposalByStudentAndPeriod(
        @Param("student") Student student, 
        @Param("period") InternshipPeriod period
    );
}
