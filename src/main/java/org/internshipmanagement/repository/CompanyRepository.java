package org.internshipmanagement.repository;

import org.internshipmanagement.model.Company;
import org.internshipmanagement.model.Company.ApprovalStatus;
import org.internshipmanagement.model.Lecturer;
import org.internshipmanagement.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByUser(User user);
    
    @Query("SELECT c FROM Company c LEFT JOIN FETCH c.user WHERE c.user = :user")
    Optional<Company> findByUserWithJoins(@Param("user") User user);
    
    Page<Company> findByApprovalStatus(ApprovalStatus status, Pageable pageable);
    
    @Query("SELECT c FROM Company c WHERE c.approvalStatus = :status " +
           "AND (LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.industry) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.address) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Company> searchApprovedCompanies(@Param("status") ApprovalStatus status, 
                                          @Param("keyword") String keyword, 
                                          Pageable pageable);
    
    @Query("SELECT c FROM Company c WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.industry) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.address) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.contactPerson) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Company> findAllWithFilter(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT DISTINCT c FROM Company c LEFT JOIN FETCH c.user WHERE c.lecturer = :lecturer")
    List<Company> findByLecturerWithUser(@Param("lecturer") Lecturer lecturer);
    
    // Dashboard statistics
    long countByApprovalStatus(ApprovalStatus status);
}
